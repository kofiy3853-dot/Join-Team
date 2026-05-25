import { NextResponse } from "next/server";
import { PrismaClient } from "@prisma/client";
import { Stripe } from "stripe";

const prisma = new PrismaClient();
const stripe = new Stripe(process.env.STRIPE_SECRET_KEY || "", {
  apiVersion: "2023-10-16" as any,
});

// Avoid next.js standard body parsing to access raw body for webhook verification
export const config = {
  api: {
    bodyParser: false,
  },
};

export async function POST(req: Request) {
  const payload = await req.text();
  const sig = req.headers.get("stripe-signature") || "";
  const webhookSecret = process.env.STRIPE_WEBHOOK_SECRET || "";

  let event: Stripe.Event;

  try {
    // 1. Verify signatures to prevent auth spoofing
    if (!sig || !webhookSecret) {
      throw new Error("Missing required checkout signatures or secret credentials.");
    }
    
    event = stripe.webhooks.constructEvent(payload, sig, webhookSecret);
  } catch (err: any) {
    console.error(`Webhook signature verification failed: ${err.message}`);
    return NextResponse.json({ error: `Webhook Error: ${err.message}` }, { status: 400 });
  }

  // 2. Process checkout completion events
  if (event.type === "checkout.session.completed") {
    const session = event.data.object as Stripe.Checkout.Session;
    
    // Extract metadata values injected during session creation
    const userId = session.metadata?.userId;
    const userEmail = session.metadata?.userEmail;

    if (userId) {
      try {
        // 3. Update account status in client schema to 'active'
        await prisma.user.update({
          where: { id: userId },
          data: { paymentStatus: "active" },
        });

        console.log(`User ID ${userId} is successfully activated via stripe webhook verification.`);
      } catch (dbError) {
        console.error(`Failed updating user ${userId} in database:`, dbError);
        return NextResponse.json({ error: "Failed database user update process" }, { status: 500 });
      }
    } else if (userEmail) {
      try {
        await prisma.user.update({
          where: { email: userEmail },
          data: { paymentStatus: "active" },
        });
        console.log(`User email ${userEmail} is successfully activated via stripe webhook verification.`);
      } catch (dbError) {
        console.error(`Failed updating user email ${userEmail} in database:`, dbError);
        return NextResponse.json({ error: "Failed database user update process" }, { status: 500 });
      }
    } else {
      console.warn("No user identification mapping metadata found insideCompleted Checkout Session.");
    }
  }

  // Return ok state to stripe handler
  return NextResponse.json({ received: true }, { status: 200 });
}
