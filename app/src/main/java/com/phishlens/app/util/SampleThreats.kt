package com.phishlens.app.util

data class ThreatSample(
    val title: String,
    val sender: String,
    val body: String,
    val type: String, // e.g. "SMS Phishing", "Banking", "Legitimate"
    val isKnownScam: Boolean
)

object SampleThreats {
    val samples = listOf(
        ThreatSample(
            title = "USPS Unpaid Parcel Fee",
            sender = "+1 (833) 492-0193",
            body = "USPS Alert: Your parcel #US9402948 has been suspended due to an incomplete delivery address and an unpaid fee of $2.85. Update your information immediately within 12 hours at https://usps-redelivery-notice.xyz/track or package will be returned to sender.",
            type = "Smishing / Package Delivery",
            isKnownScam = true
        ),
        ThreatSample(
            title = "Chase Security Lock Alert",
            sender = "CHASE-AUTH-SEC",
            body = "CHASE BANK: A login attempt was detected from Moscow, Russia on 08/19. If this was not you, your debit card will be locked in 30 mins. Verify your identity now: https://chase-security-restore.vip/verify-login?id=8394",
            type = "Bank Impersonation",
            isKnownScam = true
        ),
        ThreatSample(
            title = "Toll Services Unpaid Violation",
            sender = "+1 (415) 890-4412",
            body = "SunPass / Toll Violation Dept: You have an outstanding unpaid toll charge of $6.50 on Expressway. Avoid a $50 late penalty fee by settling payment before midnight: https://ezpass-toll-settlement.link/pay",
            type = "Toll Service Fraud",
            isKnownScam = true
        ),
        ThreatSample(
            title = "WhatsApp Winner Lottery",
            sender = "+44 7911 123456",
            body = "Congratulations! Your mobile number won the 2026 International Mobile Draw ($250,000 USD). Claim your winnings today by contacting agent on WhatsApp with your full name, passport scan, and bank account number.",
            type = "Advance Fee Scam",
            isKnownScam = true
        ),
        ThreatSample(
            title = "Electricity Disconnection UPI Fraud",
            sender = "+91 98210 44921",
            body = "URGENT NOTICE: Your electricity power supply will be disconnected tonight at 9:30 PM due to unupdated bill payment. Immediately pay overdue ₹840 to avoid disconnection via official officer UPI: electricity.bill.desk@ybl or call 9821044921.",
            type = "UPI Utility Scam",
            isKnownScam = true
        ),
        ThreatSample(
            title = "Fake Bank Officer Vishing",
            sender = "+91 98019 33201 (Voice Call)",
            body = "Caller claimed to be SBI Bank Fraud Department Manager: 'Your account is blocked due to suspicious activity. Read out the 6-digit OTP code sent to your mobile right now so I can unblock your account and restore access.'",
            type = "Vishing / Voice Call Scam",
            isKnownScam = true
        ),
        ThreatSample(
            title = "Telegram VIP Crypto Signals",
            sender = "@CryptoMaxiVIP_Signals",
            body = "100% Guaranteed Daily Returns! Join our VIP Trading Club on Telegram and earn $5,000 profit every 24 hours with zero risk. Send 0.1 BTC to secure your slot now. PnL screenshots verified by top traders!",
            type = "Investment & Crypto Fraud",
            isKnownScam = true
        ),
        ThreatSample(
            title = "Fake WhatsApp Update APK",
            sender = "WhatsApp_Update_v2.24.apk",
            body = "APK ARCHIVE METADATA: Declared App Name: 'WhatsApp Update', Package Name: 'com.mod.whatsapp.gold.update', Version: 2.24.8. Requested Permissions: BIND_ACCESSIBILITY_SERVICE, RECEIVE_SMS, READ_SMS, SYSTEM_ALERT_WINDOW.",
            type = "Sideloaded Trojan APK",
            isKnownScam = true
        ),
        ThreatSample(
            title = "Google 2-Step Verification",
            sender = "Google (22000)",
            body = "G-839201 is your Google verification code. Do not share this code with anyone. Google will never call or ask for this code.",
            type = "Legitimate Verification",
            isKnownScam = false
        )
    )
}
