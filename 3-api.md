**Mobile Development 2024/25 Portfolio**
# API Description

Student ID: `23062718`

_Complete the information above and then write your 300-word API description here. You can delete this line.__


To authenticate and store user information, Firebase Authentication, and Firestore were chosen for their seamless integration and real-time capabilities. While alternatives like Auth0 or AWS-Cognito offer broader flexibility, they often require a more complex setup Firebase provides. Similarly, Firestore's querying capabilities are limited compared to SQL solutions like Room or SQLite (Camilo 2024), its real-time synchronisation and scalability justify its use because my application requires simple querying at high volumes, for example, querying all trainers in a region, indicating that complex queries of joining tables/documents isn't necessary.

For storing saved trainers, I chose DataStore, a modern and threadsafe replacement for SharedPreferences. Although SharedPreferences is simpler, it lacks asynchronous support and scalability (Dimitrov 2024), Room was considered, but felt excessive for the simple key-value needs of storing saved trainers.

I integrated Android Keystore to store secret API keys. The hardware-backed security encryption outperforms alternative encryption methods such as SharedPreferences or custom encryption, especially in preventing reverse engineering (Safadi 2023).

To display the list of Trainers, I decided to use RecyclerView offering flexible and efficient representation of data. Despite the steeper learning curve than ListView, RecycleView's modularity allows for reusability using an Adapter to display a list of filteredTrainers, or all trainers, along with enhanced memory performance justifying the added setup.

The use of MaterialComponent TextInputLayout for my signup and search forms enhances the user experience with built-in input validation/helperText and design consistency. Alternatives like AppCompatEditText lack these features, requiring more code for the same features. MaterialComponents also ensure accessibility, adhering to the application requirements.

I used ConstraintLayout for its optimised rendering via flat view hierarchies, constraint-based positioning, and responsive design (Android Developer 2025). While more optimal than LinearLayout or FrameLayout in complex UIs, it incurs higher configuration overhead and reduced efficiency in simple layouts.

# References

Camilo, J. 2024. _From Firestore to SQL: Unlocking Firebase data connect_. Available at: https://somniosoftware.com/blog/firestore-to-sql [Accessed: 06/04/2025]


Dimitrov, I. 2024. _SharedPreferences vs. DataStore: Evolving Data Management_. Available at: https://medium.com/@ivan.k.dimitrov21/sharedpreferences-vs-datastore-evolving-data-management-ed4c902379e1 [Accessed: 06/04/2025]

Safadi, Q. 2023. _Make it harder for Reverse Engineers to get your Secret keys for Android apps_. Available at: https://medium.com/@qamar_safadi/make-it-harder-for-reverse-engineers-to-get-your-secret-keys-for-android-apps-11e67acc2adf [Accessed: 06/04/2025]

Android Developer. 2025. _Build a responsive UI with ConstraintLayout_. Available at: https://developer.android.com/develop/ui/views/layout/constraint-layout [Accessed: 06/04/2025]
