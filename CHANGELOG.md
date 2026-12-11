# [1.0.0]

- First release of `in_app_review_lite`, based on `in_app_review` 2.0.12.
- Android plugin rewritten in Java: the package no longer applies the Kotlin Gradle Plugin (KGP), which removes Flutter's KGP warning.
- Dropped the `review-ktx` and `play-services-base` Android dependencies (only `com.google.android.play:review` is needed).
- Same Dart API as `in_app_review` (`isAvailable`, `requestReview`, `openStoreListing`).
