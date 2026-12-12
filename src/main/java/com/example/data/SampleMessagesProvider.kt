package com.example.data

import com.example.model.SampleMessage

object SampleMessagesProvider {
    val samples: List<SampleMessage> = listOf(
        SampleMessage(
            id = "sample_scholarship",
            title = "Fake scholarship",
            tag = "Payment Scam Sample",
            previewLine = "URGENT DOrSU slot! Send P200 GCash fee within 1 hour...",
            fullText = "URGENT ANNOUNCEMENT!! DOrSU Special Cash Scholarship 2026-2027 (P15,000 per semester)!! Only 15 slots remaining! Send your full name, Student ID photo, and P200 GCash processing fee to 0917-555-0199 (Ma'am Grace) WITHIN 1 HOUR or your slot will be forfeited!! Forward to all class GCs now!"
        ),
        SampleMessage(
            id = "sample_typhoon",
            title = "Fake typhoon notice",
            tag = "Disaster Notice Sample",
            previewLine = "BREAKING: Signal #4 in Davao Oriental! Classes suspended...",
            fullText = "BREAKING NEWS!! SHARE IMMEDIATELY!! Super Typhoon Signal #4 declared over Mati City and all of Davao Oriental starting tonight!! All college classes and work suspended for 5 days per 'inside source'. Click bit.ly/davao-storm-alert-update to see the list of affected barangays and claim relief cash!!"
        ),
        SampleMessage(
            id = "sample_gcash",
            title = "Fake GCash prize",
            tag = "Payment Scam Sample",
            previewLine = "CONGRATS! You won P25,000 raffle! Reply OTP & P350 fee...",
            fullText = "CONGRATULATIONS! Your mobile number won P25,000 in the Nationwide Student Relief Raffle! To release your prize immediately, send your 6-digit GCash MPIN/OTP code and P350 release fee to 0998-555-0142 within 30 minutes. Do not tell anyone until claimed."
        ),
        SampleMessage(
            id = "sample_clickbait",
            title = "Clickbait headline",
            tag = "Misleading Sample",
            previewLine = "SHOCKING: All universities switching to permanent online...",
            fullText = "SHOCKING!! 100% CONFIRMED DAW: All colleges in Mindanao will cancel face-to-face classes for the ENTIRE YEAR starting Monday!! Doctors and officials are panicking - SHARE THIS BEFORE IT GETS DELETED!! Click tinyurl.com/shocking-school-update for the full secret list!"
        ),
        SampleMessage(
            id = "sample_unverified_rumor",
            title = "Unverified rumor",
            tag = "Rumor / Unverified Sample",
            previewLine = "Someone said the mayor will give P5,000 cash to all students tomorrow...",
            fullText = "Hi everyone, my cousin said Mayor's office will give P5,000 cash assistance to all college students tomorrow at the city hall. No registration needed, just bring your school ID. Not sure if true but please share so students won't miss it."
        ),
        SampleMessage(
            id = "sample_legit_announcement",
            title = "Official-style announcement",
            tag = "Legit-Looking Sample",
            previewLine = "DOST-SEI scholarship application dates posted on official channels...",
            fullText = "DOST-SEI announces the scholarship application schedule for qualified incoming college students. Applicants are advised to check the official DOST-SEI website and verified social media pages for requirements, deadlines, and application procedures. Do not send payment to personal accounts."
        )
    )
}
