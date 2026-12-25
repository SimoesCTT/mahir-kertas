# Mahir Kertas Pro — v1.1 plan

Price: **US$4.99/month**, Singapore Stripe payment link (to be created in the
signed-in Stripe dashboard; no link exists yet, so nothing is sold yet).

## Free (v1.0 launch, and v1.1 free tier)
- Darjah 1–3, Campuran + Perbendaharaan Kata topics
- 3 papers per day
- Answer key (Skema), share, print/PDF

## Pro (v1.1)
- All levels Darjah 1–6 + Menengah 1–2, all topics
- Unlimited papers
- New question-bank drops first

## Gating
`ProGate.kt` holds the tier rules (free levels/topics/daily cap) and is unit
tested. It is deliberately NOT wired into MainActivity in v1.0: the launch
build is fully free, and limits only switch on in v1.1 once the Stripe link
is real and verified, so nobody is charged for the same free APK.
Unlock in v1.1: buyer pays via Stripe link, receives unlock code by email
(support amexsimoes@gmail.com), enters it in-app; code checked offline
against a rotating monthly code list shipped in updates. Honest limit:
offline codes can be shared; acceptable at this price, revisit with a
server check only if sales warrant rent.
