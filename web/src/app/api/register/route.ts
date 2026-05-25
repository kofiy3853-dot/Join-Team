import { NextResponse } from "next/server";
import { PrismaClient } from "@prisma/client";
import { Stripe } from "stripe";
import crypto from "crypto";

const prisma = new PrismaClient();

// Initialize Stripe handler with environment key
const stripe = new Stripe(process.env.STRIPE_SECRET_KEY || "", {
  apiVersion: "2023-10-16" as any, // Standard stable API version
});

// SHA-256 local hash helper for password safety
function hashPassword(password: string): string {
  return crypto.createHash("sha256").update(password).digest("hex");
}

export async function POST(req: Request) {
  try {
    const { fullName, email, password, momoNetwork, momoNumber, momoAmountNext } = await req.json();

    // Verify inputs aren't empty
    if (!fullName || !email || !password || !momoNetwork || !momoNumber || !momoAmountNext) {
      return NextResponse.json(
        { error: "Validation parameters: Full Name, Email, Password, Network, Number, and Amount are required." },
        { status: 400 }
      );
    }

    if (password.length < 6) {
      return NextResponse.json(
        { error: "Password must be at least 6 characters in length." },
        { status: 400 }
      );
    }

    // Validate Momo number
    if (momoNumber.length !== 10 || !momoNumber.startsWith("0")) {
      return NextResponse.json(
        { error: "Please enter a valid 10-digit Ghana mobile number starting with 0." },
        { status: 400 }
      );
    }

    // Validate GHS range
    const amountVal = parseFloat(momoAmountNext);
    if (isNaN(amountVal) || amountVal < 50.0 || amountVal > 500.0) {
      return NextResponse.json(
        { error: "Payment amount must be between GHS 50 and GHS 500." },
        { status: 400 }
      );
    }

    // 1. Check if user already exists
    const existingUser = await prisma.user.findUnique({
      where: { email },
    });

    if (existingUser) {
      return NextResponse.json(
        { error: "An account with this email address is already registered." },
        { status: 400 }
      );
    }

    // 2. Hash password and insert user into database with status "pending"
    const passwordHash = hashPassword(password);
    const user = await prisma.user.create({
      data: {
        fullName,
        email,
        passwordHash,
        paymentStatus: "pending",
      },
    });

    // Return Registration Data to show Front-end USSD/STK PIN dialog prompting
    return NextResponse.json({
      success: true,
      userId: user.id,
      email: user.email,
      fullName: user.fullName,
      momoNetwork,
      momoNumber,
      momoAmount: amountVal.toFixed(2),
    });

  } catch (error: any) {
    console.error("Registration error encountered on server:", error);
    return NextResponse.json(
      { error: "Internal Server Error occurred: " + error.message },
      { status: 500 }
    );
  }
}
