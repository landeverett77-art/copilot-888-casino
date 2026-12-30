# Copilot 888 — Gambling Decision Support

Native Android application built with Kotlin and Jetpack Compose. This is a gambling helper and analysis tool, not a casino game, game lobby, or wagering platform.

## Purpose
Help users make better-informed gambling decisions by explaining odds, comparing a user's probability estimate with offered prices, and showing the mathematical consequences of a bet. It cannot predict random outcomes or guarantee wins.

## Current app foundation
- Decision dashboard: overview panel, honest empty-state session/record metrics, quick links to the core tools, and a probability-focused insight card.
- Bet value analyzer: stake, decimal odds, user-estimated win probability, break-even probability, potential net win, expected value, and expected return.
- Strategy workspace for future rule-specific blackjack analysis, poker hand equity, and sports/event odds comparison.
- Session-tracking and learning sections outlining planned tools and core probability concepts.
- Native Android Compose interface and APK build workflow.

## Mathematical model
For decimal odds (d), stake (s), and estimated win probability (p):
- Break-even probability = (1 / d).
- Potential net win = (s(d - 1)).
- Expected value = (p \times s(d - 1) - (1-p) \times s).

The probability is supplied by the user. It is not a Copilot prediction. Positive expected value is meaningful only if the probability estimate is well-calibrated and the odds/rules are accurate.

## Important limits
- Slot and roulette outcomes are random; previous results do not predict the next spin.
- Strategy can matter in some skill-influenced games, but the correct analysis depends on exact rules and conditions.
- Do not describe any feature as a guaranteed winning system or use fabricated signals, streaks, or predictions.
- No automatic betting, deposits, withdrawals, or real-money transactions are implemented.
- Session and stop-limit tools should help users stay within limits, not encourage chasing losses.

## Research references
- Ontario Lottery and Gaming Corporation (OLG) PlaySmart: gambling myths, randomness, and game strategy.
- OLG PlaySmart: house edge, payout odds, and return-to-player.
- GitHub code research: open-source expected-value and odds-conversion implementations were reviewed as algorithm references. No third-party code was copied into this foundation.

## Build
`gradle --no-daemon assembleDebug`

APK output: `app/build/outputs/apk/debug/app-debug.apk`.
