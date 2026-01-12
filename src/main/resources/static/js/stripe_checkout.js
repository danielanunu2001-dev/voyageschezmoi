// Minimal client example to initiate checkout and confirm a PaymentIntent using Stripe.js.
// Usage notes:
// - Include Stripe.js in your page: <script src="https://js.stripe.com/v3/"></script>
// - Ensure you expose your Stripe publishable key (e.g., via meta tag or server-side rendering)
// - This example assumes a card element is mounted and a Payment Element is not configured for brevity.

async function startCheckout(userId, voyageIds, stripePublishableKey) {
    // 1) Request payment intents for the selected voyages
    const resp = await fetch('/api/booking/checkout', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ userId: userId, voyageIds: voyageIds })
    });

    if (!resp.ok) throw new Error('Failed to create payment intents');

    const intents = await resp.json(); // array of {clientSecret, paymentIntentId, amount, reservationId}

    // 2) For demo: handle each intent by asking the user to confirm payment via Stripe.js
    const stripe = Stripe(stripePublishableKey);

    for (const it of intents) {
        console.log('Intent received', it);
        // In production, mount Stripe Elements to collect payment method. For demo with test card, use confirmCardPayment.
        // Here we use a simple prompt to collect a test card token (tok_visa). Don't do this in prod.
        const useTestToken = true; // replace with real card collection
        if (useTestToken) {
            // This approach simulates confirmation for testing by calling the backend webhook or using test helpers.
            // In real flow, you would call stripe.confirmCardPayment(it.clientSecret, {payment_method: {card: cardElement}})
            alert('Payment intent created for reservation ' + it.reservationId + '. In a real app, collect card info and call stripe.confirmCardPayment(clientSecret).');
        }
    }
}
