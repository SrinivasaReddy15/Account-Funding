<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <title>Fund Wallet</title>
    <script src="https://checkout.razorpay.com/v1/checkout.js"></script>

    <style>
        body {
            font-family: Arial, sans-serif;
            background: #f4f6f8;
            display: flex;
            justify-content: center;
            align-items: center;
            height: 100vh;
        }

        .wallet-card {
            background: white;
            padding: 25px;
            width: 350px;
            border-radius: 10px;
            box-shadow: 0 4px 10px rgba(0,0,0,0.1);
            text-align: center;
        }

        h2 {
            margin-bottom: 20px;
        }

        .amount {
            font-size: 20px;
            margin-bottom: 20px;
            color: #2e7d32;
            font-weight: bold;
        }

        button {
            background: #3399cc;
            color: white;
            border: none;
            padding: 12px 20px;
            font-size: 16px;
            border-radius: 5px;
            cursor: pointer;
            width: 100%;
        }

        button:hover {
            background: #287ba5;
        }
    </style>
</head>

<body>

<div class="wallet-card">
    <h2>Fund Your Wallet</h2>

    <div class="amount">
        Pay ₹<%= request.getAttribute("amount") %>
    </div>

    <button onclick="payNow(
        '<%= request.getAttribute("orderId") %>',
        '<%= request.getAttribute("amount") %>'
    )">
        Pay Now
    </button>
</div>

<script>
    function payNow(orderId, amount) {
        const id = '<%= request.getAttribute("walletId") %>';
        const options = {
            key: "rzp_test_RxtfJsvLKV4k0H",
            amount: amount * 100,
            currency: "INR",
            name: "Wallet App",
            description: "Wallet Funding",
            order_id: orderId,

            handler: function (response) {
                alert("Payment Successful!");

            }
        };

        const rzp = new Razorpay(options);
        rzp.open();
    }
</script>

</body>
</html>
