# Copilot 888 — Gambling Decision Support

Native Android application built with Kotlin and Jetpack Compose. This is a gambling helper and analysis tool, not a casino game, game lobby, or wagering platform.

## Purpose
Help users make better-informed gambling decisions by explaining odds, comparing a user's probability estimate with offered prices, and showing the mathematical consequences of a bet. It cannot predict random outcomes or guarantee wins.

## Current app foundation
- Decision dashboard: overview panel, honest empty-state session/record metrics, quick links to the core tools, and a probability-focused insight card.
- Bet value analyzer: stake, decimal odds, user-estimated win probability, break-even probability, potential net win, expected value, and expected return.
- Slot paytable analyzer: editable outcome rows, payout multipliers, optional outcome probabilities, theoretical RTP, any-return hit frequency, profit-making hit frequency, and expected net per spin when a complete probability model is supplied.
- Separate fields for operator-disclosed RTP and hit frequency, with a source note; entered disclosures are not presented as independently verified.
- Slot math engine: exact enumeration of a single payline from supplied reel strips with uniformly likely stops and explicit symbol-combination pay rules. Bonus rounds, wild/scatter behavior, weighted stops, and feature-state transitions are not inferred.
- Poker engine: Texas Hold'em five-to-seven-card hand evaluation, wheel straights, full hand-category and kicker comparison, and Monte Carlo win/tie/loss plus pot-equity estimates against uniformly random opponent hands.
- Poker quick calculator integrated into the Strategy workspace; accepts hero cards, 0–5 community cards, and 1–9 opponents. Supports random opponent cards or user-entered exact two-card combos with optional relative weights (for example, `AS QD; KC KH@2`), filters dead cards, and splits multiway ties into pot equity. Range estimates reflect only the assumptions entered, not observed opponent holdings.
- Blackjack finite-shoe dealer probability engine: removes entered player cards and dealer upcard, supports 1–8 decks and dealer stands/hits soft 17, and calculates dealer bust and 17–21 outcome probabilities. Calculation runs off the UI thread. This is dealer-outcome analysis, not a full hit/stand/double/split strategy solver.
- Provably-fair dice verifier ported from the MIT-licensed `nepster-web/gambling-tech` RngTillHundred algorithm: recomputes HMAC-SHA512 dice results from disclosed server seed, client seed and nonce; optionally checks the revealed server seed against a published SHA-256 commitment. This is only valid for sites using that exact documented algorithm and conventions. Attribution and MIT terms are in THIRD_PARTY_NOTICES.md.
- Roulette exact odds engine: European single-zero and American double-zero wheels, straight-up, even-money, dozen, and column bets, exact winning-pocket percentages, net payout ratios, and expected net per stake unit.
- Sports odds value tool: two-way decimal odds, raw implied probabilities, bookmaker overround, normalized no-vig probabilities, fair decimal odds, and expected value using a separately entered user probability estimate. No-vig market probability is labelled as a market baseline, not an independent prediction.
- Session-tracking and learning sections outlining planned tools and core probability concepts.
- Native Android Compose interface and APK build workflow.

## Mathematical model
For decimal odds (d), stake (s), and estimated win probability (p):
- Break-even probability = (1 / d).
- Potential net win = (s(d - 1)).
- Expected value = (p \times s(d - 1) - (1-p) \times s).

The probability is supplied by the user. It is not a Copilot prediction. Positive expected value is meaningful only if the probability estimate is well-calibrated and the odds/rules are accurate.

## Important limits
- A slot paytable alone does not determine RTP or hit frequency. The app reports unknown rather than inventing probabilities when reel weights or complete outcome data are absent.
- Exact reel enumeration currently models one payline with independent, uniformly selected stops and explicit symbol-combination rules. Real games with bonus rounds, wilds, scatters, weighted stops, or stateful features require those mechanics to be modelled before the result can represent the whole game.
- Slot and roulette outcomes are random; previous results do not predict the next spin.
- Strategy can matter in some skill-influenced games, but the correct analysis depends on exact rules and conditions.
- Do not describe any feature as a guaranteed winning system or use fabricated signals, streaks, or predictions.
- No automatic betting, deposits, withdrawals, or real-money transactions are implemented.
- Session and stop-limit tools should help users stay within limits, not encourage chasing losses.

## Research references
- Ontario Lottery and Gaming Corporation (OLG) PlaySmart: gambling myths, randomness, and game strategy.
- OLG PlaySmart: house edge, payout odds, and return-to-player.
- GitHub code research: open-source expected-value and odds-conversion implementations were reviewed as algorithm references. The documented MIT-licensed `nepster-web/gambling-tech` dice algorithm was adapted with attribution in THIRD_PARTY_NOTICES.md; other reviewed repositories were not copied.

## Build
`gradle --no-daemon assembleDebug`

APK output: `app/build/outputs/apk/debug/app-debug.apk`.

## Device requirements
Copilot 888's probability, odds, and strategy calculations are software-only and do not require a cellular modem, Bluetooth, GPS, camera, or external hardware. Hardware readings are not used as inputs; unavailable device hardware therefore does not produce misleading blank telemetry.
