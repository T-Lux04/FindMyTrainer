package com.example.mob_dev_portfolio

import AuthHelper
import com.example.mob_dev_portfolio.utils.BackupTrainerPreferences
import com.example.mob_dev_portfolio.utils.KeystoreHelper
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.mob_dev_portfolio.databinding.ActivityMainBinding
import com.example.mob_dev_portfolio.home.HomeFragment
import com.example.mob_dev_portfolio.savedTrainers.SavedTrainersFragment
import com.example.mob_dev_portfolio.search.SearchFormFragment
import com.example.mob_dev_portfolio.search.Trainer
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var authHelper: AuthHelper
    private lateinit var backupTrainerPreferences: BackupTrainerPreferences
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val db: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        val view = binding.root
        setContentView(view)

        authHelper = AuthHelper(auth, db)
        // Set apiUrl in android keystore
        val apiUrl = KeystoreHelper.retrieveApiKey(this)
        if (apiUrl == null) {
            KeystoreHelper.storeApiKey(this, "AIzaSyBCd2SoL-EqDDeRSKkQ7_EZ7N-3g1G6X2k")
        }

        //Adding backup data
        backupTrainerPreferences = BackupTrainerPreferences(applicationContext)
        initialiseBackupData()

        // Set up BottomNavigationView
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                // Set fragment to home
                R.id.nav_home -> {
                    setFragment(HomeFragment())
                    true
                }
                // Set fragment to search
                R.id.nav_search -> {
                    setFragment(SearchFormFragment())
                    true
                }
                // Set fragment to saved trainers
                R.id.nav_saved -> {
                    setFragment(SavedTrainersFragment())
                    true
                }
                //Logout button
                R.id.nav_logout ->{
                    authHelper.logout(this)
                    true
                }

                else -> false
            }
        }

        // Set default fragment
        if (savedInstanceState == null) {
            binding.bottomNavigation.selectedItemId = R.id.nav_home
        }
    }
    // Set Fragment
    private fun setFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(binding.fragmentContainerView.id, fragment)
            .commit()
    }
    // Set up backup data if firebase breaks
    private fun initialiseBackupData(){
        lifecycleScope.launch{
            val trainers = listOf(
                Trainer(
                    id = "1",
                    name = "John Doe",
                    location = "BN457AW",
                    bio = "Certified trainer with expertise in functional fitness and injury prevention. Helping clients build strength, flexibility, and confidence—one rep at a time.",
                    specialty = "Body building",
                    imageUrls = listOf("https://th.bing.com/th/id/OIP.KKP8cNeyXOQ-je3r00hsEwAAAA?w=375&h=250&rs=1&pid=ImgDetMain",
                        "https://www.quickread.co.za/wp-content/uploads/2019/02/fitness-coach-1.png",
                        "https://th.bing.com/th/id/OIP.nNvh_OHNln4-CySwQDQDzwHaDt?rs=1&pid=ImgDetMain"),
                    pricePerHour = 60,
                    profileImage = "https://img.freepik.com/premium-photo/portrait-smiling-muscle-man-personal-trainer_366165-4519.jpg",
                    email = "trainer5@trainer.com"
                ),
                Trainer(
                    id = "2",
                    name = "Jane Smith",
                    location = "RG422PR",
                    bio = "Certified personal trainer with a passion for helping individuals achieve their fitness goals. Specializing in strength training, weight loss, and body transformation.",
                    specialty = "Senior",
                    imageUrls = listOf("https://www.exercise.com/blog/wp-content/uploads/2017/08/personal-trainer-motivates-client-doing-push-ups_73589162-1600x1600.jpg",
                        "https://www.skinny2fit.com/wp-content/uploads/2018/10/What-is-Their-Area-of-Expertise.jpg",
                        "https://shinli-art.com/wp-content/uploads/2022/03/Personal-trainer.jpg"),
                    pricePerHour = 40,
                    profileImage = "https://thumbs.dreamstime.com/b/personal-trainer-gym-portrait-man-healthy-lifestyle-fitness-motivation-strong-guy-mexico-confident-mexican-coach-261185416.jpg",
                    email = "trainer@trainer.com"
                ),
                Trainer(
                    id = "3",
                    name = "Bob2",
                    location = "DD76DN",
                    bio = "Helping you achieve your fitness goals with personalized training and motivation. Whether it’s weight loss, muscle gain, or improving performance—let’s crush it together!",
                    specialty = "Weightloss",
                    imageUrls = listOf("https://i0.wp.com/ironorrfitness.com/wp-content/uploads/2023/02/weight-loss-Personal-Trainer-San-Diego-1024x693.jpg",
                        "https://thehomedweller.com/wp-content/uploads/2021/04/Elliptical-5.jpg",
                        "https://res.cloudinary.com/dvjfemxbz/image/upload/c_scale,f_auto,q_60,w_1000/v1679312077/748d60d7-b155-4bb0-a0e6-32f63824996e_chhvn2.png"),
                    pricePerHour = 20,
                    profileImage = "https://img.freepik.com/premium-photo/young-mexican-features-man-personal-trainer-with-arms-crossed-smiling-gym_641878-382.jpg",
                    email = "trainer2@trainer.com"
                ),
                Trainer(
                    id = "4",
                    name = "George Bush",
                    location = "SA459RS",
                    bio = "Helping you achieve your fitness goals with personalized training and motivation. Whether it’s weight loss, muscle gain, or improving performance—let’s crush it together!",
                    specialty = "Weightloss",
                    imageUrls = listOf("https://i0.wp.com/ironorrfitness.com/wp-content/uploads/2023/02/weight-loss-Personal-Trainer-San-Diego-1024x693.jpg",
                        "https://thehomedweller.com/wp-content/uploads/2021/04/Elliptical-5.jpg",
                        "https://res.cloudinary.com/dvjfemxbz/image/upload/c_scale,f_auto,q_60,w_1000/v1679312077/748d60d7-b155-4bb0-a0e6-32f63824996e_chhvn2.png"),
                    pricePerHour = 80,
                    profileImage = "https://img.freepik.com/premium-photo/young-mexican-features-man-personal-trainer-with-arms-crossed-smiling-gym_641878-382.jpg",
                    email = "trainer4@trainer.com"
                ),
                Trainer(
                    id = "5",
                    name = "Sophie Bennett",
                    location = "W1D4EG",
                    bio = "Certified PT focused on empowering women to feel strong, confident, and unstoppable. From strength training to flexibility—your goals are my mission.",
                    specialty = "Performance",
                    imageUrls = listOf(
                        "https://wallpaperaccess.com/full/2591632.jpg",
                        "https://www.origym.co.uk/wp-content/uploads/2021/03/Personal-Trainer-Apprenticeships-Explained.webp",
                        "https://th.bing.com/th/id/OIP.tV8axOaeN0uFEDvBIGSMBgHaE8?w=1200&h=800&rs=1&pid=ImgDetMain"
                    ),
                    pricePerHour = 65,
                    profileImage = "https://images.pexels.com/photos/3768722/pexels-photo-3768722.jpeg?auto=compress&cs=tinysrgb&w=800",
                    email = "sophie.pt@trainer.com"
                ),
                Trainer(
                    id = "6",
                    name = "Mark Davis",
                    location = "LS29JT",
                    bio = "Ex-military trainer now focused on high-intensity bootcamps, fat shredding, and building mental toughness. Your transformation starts with discipline!",
                    specialty = "Body building",
                    imageUrls = listOf(
                        "https://www.libm.co.uk/wp-content/uploads/2017/09/35-Personal-Trainer-Fitness-Instructor-Course.jpg",
                        "https://www.nextinsurance.com/wp-content/uploads/2018/04/iStock-619275952.jpg"
                    ),
                    pricePerHour = 75,
                    profileImage = "https://img.freepik.com/premium-photo/personal-trainer-empowerment-journey-fitness-generative-ai_94628-7802.jpg",
                    email = "mark@bootcampstrong.co.uk"
                ),
                Trainer(
                    id = "7",
                    name = "Emily Chen",
                    location = "BS16JZ",
                    bio = "Functional fitness and athletic expert. I help you move better, feel better, and train pain-free—whether you're recovering from injury or optimizing performance.",
                    specialty = "Athletic",
                    imageUrls = listOf(
                        "https://th.bing.com/th/id/OIP._HdWGZF2lnK-Jj64UT_RywHaDt?w=900&h=451&rs=1&pid=ImgDetMain",
                        "https://mkl-sitecore102-prod-326360-cdn-endpoint.azureedge.net/~/media/markelcom/brand-refresh/industries/personal-trainer_gettyimages-1346316715_2000x1000.jpg?h=1000&iar=0&w=2000&rev=45e77f2acbcd49bdb450a07afd181208&hash=0C020721EC717AF57768F4F51D914700",
                        "https://thumbs.dreamstime.com/z/personal-female-coach-showing-correct-form-exercise-to-her-client-personal-female-coach-showing-correct-form-166283730.jpg?w=768"
                    ),
                    pricePerHour = 60,
                    profileImage = "https://img.freepik.com/premium-photo/closeup-portrait-beautiful-woman-personal-trainer-with-radiant-smile-ponytail_928211-15307.jpg",
                    email = "emily.rehabfit@gmail.com"
                )

            )
            backupTrainerPreferences.saveTrainers(trainers)
        }
    }
}





