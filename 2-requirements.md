**Mobile Development 2024/25 Portfolio**
# Requirements

Student ID: `23062718`

**Functional Requirements:**

User Management:
- Users must be able to sign up as either a Trainer or Client using email/password.
- Users must be able to log in and log out securely.
- Trainers must be able to specify their email, specialty, location and pricing when signing up.

Trainer Search & Filtering:
- Clients must be able to filter for Trainers by location, specialty, experience, and pricing.
- Clients must be able to view a Trainer’s full profile before initiating contact.
- Clients must be able to save Trainers they like for future reference.

Advetisement:
- Clients will be able to view promotions and advertisement from different companies.
- Clients can redirect to the companies website, when selecting the ad, to profit of promotions.
- Clients can swipe through promotions at there own pace.


**Non-Functional Requirements:**

Performance & Reliability:
- The app must support real-time database for accurate information.
- The search feature must return results within 2 seconds for optimal user experience.
- The filter feature must update the list/recycleView within 1 second for optimal user experience.

Usability & Accessibility:
- The app must follow a Cohesive Design layout for an intuitive UI.
- The app must be fully accessible, including fonts, images, color-scheme and themes in accordance of the (WCAG) 2.2 AA guilde lines.
- Forms (e.g., sign-up, log-in) must have real-time validation to prevent errors.
- Users should remain signed in after logging in, even after ending the app, to increase the user experience. 

Scalability & Maintainability:
- The system must be scalable, allowing future features like video consultations, chat system and booking system.
- The backend must use a feature-based modularized architecture with MVVM architectual patterns for easy maintenance and updates.

Security:
- Users must be able to login securely to protect personal information.
- User passwords must be atleast 8 characters, include lower and upper-case, numbers and special characters for maximum password security.
- Passwords should be stored securely using strong encryption e.i. Hashing.
