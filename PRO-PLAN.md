# Mahir Kertas Pro — v1.1 (live)

Price: **US$4.99/month**, Singapore Stripe: https://buy.stripe.com/cNi5kwbuT4tP1Bn9XRbbG0x

## Free
- Darjah 1-3, Campuran + Perbendaharaan Kata
- 3 papers per day
- Answer key (Skema), share, print/PDF

## Pro
- All levels Darjah 1-6 + Menengah 1-2, all topics, unlimited papers

## Gating and fulfilment (implemented v1.1.0, versionCode 2)
`ProGate.kt` is wired into MainActivity: level/topic/daily-cap checks with
Malay upsell messages, status line, "Naik Taraf Pro" button opening the
Stripe link, and an unlock-code field. Codes are monthly
(MKyyyymm-XXXX-XXXX-XXXX, 12 random chars); only SHA-256 hashes ship in the
app, the code list is private and never committed. A code unlocks until the
end of its month, checked offline.
Fulfilment: on Stripe payment, email the buyer the current + next month
codes for the first payment (covers the paid month), then that month's code
on each renewal. Support: amexsimoes@gmail.com. Honest limit: a monthly code
can be shared within its month; acceptable at this price, revisit with a
server check only if sales warrant rent.
