<%@ page language="java" contentType="text/html; charset=UTF-8"
pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Fund Wallet</title>
    <!-- Razorpay Checkout JS -->
    <script src="https://checkout.razorpay.com/v1/checkout.js"></script>
</head>
<body>
<h2>Fund Your Wallet</h2>

<!-- Pay button -->
<button onclick="payNow('<%= request.getAttribute("orderId") %>', '<%= request.getAttribute("amount") %>')">
Pay ₹<%= request.getAttribute("amount") %>
</button>

<script>
    function payNow(orderId, amount) {
        var options = {
            "key": "rzp_test_RLNlHgXlyIkihn",   // Replace with your Razorpay Key ID
            "amount": amount * 100,    // Amount in paise
            "currency": "INR",
            "name": "Wallet App",
            "description": "Wallet Funding",
            "order_id": orderId,       // Order ID from backend
            "handler": function (response) {
                // Send payment details back to backend
                fetch("/api/payment/confirm", {
                    method: "POST",
                    headers: { "Content-Type": "application/json" },
                    body: JSON.stringify({
                        razorpayPaymentId: response.razorpay_payment_id,
                        razorpayOrderId: response.razorpay_order_id,
                        razorpaySignature: response.razorpay_signature
                    })
                });
                alert("Payment Successful! Please wait while we update your wallet.");
            }
        };
        var rzp1 = new Razorpay(options);
        rzp1.open();
    }
</script>
</body>
</html>