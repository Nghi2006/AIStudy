package com.aistudy.aistudy.progress

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.aistudy.aistudy.R
import com.aistudy.aistudy.auth.LoginActivity
import com.aistudy.aistudy.auth.PasswordHasher
import com.aistudy.aistudy.database.AppDatabase
import com.aistudy.aistudy.database.Profile
import com.aistudy.aistudy.database.ProfileDao
import com.aistudy.aistudy.database.ProfileDefaults
import com.aistudy.aistudy.database.User
import com.aistudy.aistudy.database.UserDao

class EditProfileActivity : AppCompatActivity() {

    private lateinit var userDao: UserDao
    private lateinit var profileDao: ProfileDao
    private var userId: Long = -1L
    private lateinit var user: User
    private lateinit var profile: Profile

    private lateinit var editFullName: EditText
    private lateinit var editEmail: EditText

    private lateinit var choiceLevelJunior: TextView
    private lateinit var choiceLevelHigh: TextView
    private lateinit var choiceLevelUni: TextView

    private lateinit var choiceSubjectMath: TextView
    private lateinit var choiceSubjectScience: TextView
    private lateinit var choiceSubjectCode: TextView
    private lateinit var choiceSubjectHistory: TextView
    private lateinit var choiceSubjectLanguage: TextView
    private lateinit var choiceSubjectOther: TextView

    private lateinit var choiceStyleShort: TextView
    private lateinit var choiceStyleStepwise: TextView
    private lateinit var choiceStyleDetailed: TextView

    private lateinit var editCurrentPassword: EditText
    private lateinit var editNewPassword: EditText
    private lateinit var editConfirmPassword: EditText
    private lateinit var btnSave: Button

    private var selectedLevel: String? = ProfileDefaults.LEVEL_HIGH
    private var selectedStyle: String? = ProfileDefaults.STYLE_STEPWISE
    private val selectedSubjects = hashSetOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_profile_edit)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        userId = intent.getLongExtra("user_id", -1L)
        if (userId == -1L) {
            userId = getSharedPreferences(LoginActivity.PREFS_AUTH, MODE_PRIVATE)
                .getLong(LoginActivity.KEY_USER_ID, -1L)
        }

        if (userId == -1L) {
            Toast.makeText(this, "User authentication failed!", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val db = AppDatabase.getInstance(this)
        userDao = db.userDao()
        profileDao = db.profileDao()

        ProfileDefaults.ensureExists(profileDao, userId)

        val loadedUser = userDao.getById(userId)
        val loadedProfile = profileDao.getByUserId(userId)

        if (loadedUser == null || loadedProfile == null) {
            Toast.makeText(this, "Profile data not found!", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        user = loadedUser
        profile = loadedProfile

        try {
            initViews()
            loadCurrentData()
            setupListeners()
        } catch (e: Exception) {
            android.util.Log.e("EditProfileActivity", "Error loading views", e)
            Toast.makeText(this, "Error loading screen: ${e.message}", Toast.LENGTH_LONG).show()
            finish()
        }
    }

    private fun initViews() {
        findViewById<ImageButton>(R.id.btn_back).setOnClickListener { finish() }

        editFullName = findViewById(R.id.edit_full_name)
        editEmail = findViewById(R.id.edit_email)

        choiceLevelJunior = findViewById(R.id.choice_level_junior)
        choiceLevelHigh = findViewById(R.id.choice_level_high)
        choiceLevelUni = findViewById(R.id.choice_level_uni)

        choiceSubjectMath = findViewById(R.id.choice_subject_math)
        choiceSubjectScience = findViewById(R.id.choice_subject_science)
        choiceSubjectCode = findViewById(R.id.choice_subject_code)
        choiceSubjectHistory = findViewById(R.id.choice_subject_history)
        choiceSubjectLanguage = findViewById(R.id.choice_subject_language)
        choiceSubjectOther = findViewById(R.id.choice_subject_other)

        choiceStyleShort = findViewById(R.id.choice_style_short)
        choiceStyleStepwise = findViewById(R.id.choice_style_stepwise)
        choiceStyleDetailed = findViewById(R.id.choice_style_detailed)

        editCurrentPassword = findViewById(R.id.edit_current_password)
        editNewPassword = findViewById(R.id.edit_new_password)
        editConfirmPassword = findViewById(R.id.edit_confirm_password)
        btnSave = findViewById(R.id.btn_save)
    }

    private fun loadCurrentData() {
        val displayName = user.fullName.takeIf { !it.isNullBlank() }
            ?: user.email.orEmpty().substringBefore("@")
        editFullName.setText(displayName)
        editEmail.setText(user.email.orEmpty())

        selectedLevel = profile.level ?: ProfileDefaults.LEVEL_HIGH
        selectedStyle = profile.style ?: ProfileDefaults.STYLE_STEPWISE

        selectedSubjects.clear()
        if (!profile.subjects.isNullEmpty()) {
            selectedSubjects.addAll(profile.subjects!!.split(","))
        }

        updateLevelUi()
        updateSubjectsUi()
        updateStyleUi()
    }

    private fun setupListeners() {
        choiceLevelJunior.setOnClickListener {
            selectedLevel = ProfileDefaults.LEVEL_JUNIOR
            updateLevelUi()
        }
        choiceLevelHigh.setOnClickListener {
            selectedLevel = ProfileDefaults.LEVEL_HIGH
            updateLevelUi()
        }
        choiceLevelUni.setOnClickListener {
            selectedLevel = ProfileDefaults.LEVEL_UNI
            updateLevelUi()
        }

        choiceSubjectMath.setOnClickListener { toggleSubject(ProfileDefaults.SUBJECT_MATH) }
        choiceSubjectScience.setOnClickListener { toggleSubject(ProfileDefaults.SUBJECT_SCIENCE) }
        choiceSubjectCode.setOnClickListener { toggleSubject(ProfileDefaults.SUBJECT_CODE) }
        choiceSubjectHistory.setOnClickListener { toggleSubject(ProfileDefaults.SUBJECT_HISTORY) }
        choiceSubjectLanguage.setOnClickListener { toggleSubject(ProfileDefaults.SUBJECT_LANGUAGE) }
        choiceSubjectOther.setOnClickListener { toggleSubject(ProfileDefaults.SUBJECT_OTHER) }

        choiceStyleShort.setOnClickListener {
            selectedStyle = ProfileDefaults.STYLE_SHORT
            updateStyleUi()
        }
        choiceStyleStepwise.setOnClickListener {
            selectedStyle = ProfileDefaults.STYLE_STEPWISE
            updateStyleUi()
        }
        choiceStyleDetailed.setOnClickListener {
            selectedStyle = ProfileDefaults.STYLE_DETAILED
            updateStyleUi()
        }

        btnSave.setOnClickListener { saveProfile() }
    }

    private fun toggleSubject(subject: String) {
        if (subject in selectedSubjects) {
            if (selectedSubjects.size > 1) {
                selectedSubjects.remove(subject)
            } else {
                Toast.makeText(this, "Please select at least 1 subject!", Toast.LENGTH_SHORT).show()
                return
            }
        } else {
            selectedSubjects.add(subject)
        }
        updateSubjectsUi()
    }

    private fun updateLevelUi() {
        setChoiceSelected(choiceLevelJunior, selectedLevel == ProfileDefaults.LEVEL_JUNIOR)
        setChoiceSelected(choiceLevelHigh, selectedLevel == ProfileDefaults.LEVEL_HIGH)
        setChoiceSelected(choiceLevelUni, selectedLevel == ProfileDefaults.LEVEL_UNI)
    }

    private fun updateSubjectsUi() {
        setSubjectSelected(choiceSubjectMath, ProfileDefaults.SUBJECT_MATH in selectedSubjects)
        setSubjectSelected(choiceSubjectScience, ProfileDefaults.SUBJECT_SCIENCE in selectedSubjects)
        setSubjectSelected(choiceSubjectCode, ProfileDefaults.SUBJECT_CODE in selectedSubjects)
        setSubjectSelected(choiceSubjectHistory, ProfileDefaults.SUBJECT_HISTORY in selectedSubjects)
        setSubjectSelected(choiceSubjectLanguage, ProfileDefaults.SUBJECT_LANGUAGE in selectedSubjects)
        setSubjectSelected(choiceSubjectOther, ProfileDefaults.SUBJECT_OTHER in selectedSubjects)
    }

    private fun updateStyleUi() {
        setChoiceSelected(choiceStyleShort, selectedStyle == ProfileDefaults.STYLE_SHORT)
        setChoiceSelected(choiceStyleStepwise, selectedStyle == ProfileDefaults.STYLE_STEPWISE)
        setChoiceSelected(choiceStyleDetailed, selectedStyle == ProfileDefaults.STYLE_DETAILED)
    }

    private fun setChoiceSelected(view: TextView, selected: Boolean) {
        view.setBackgroundResource(
            if (selected) R.drawable.bg_onboarding_choice_selected
            else R.drawable.bg_onboarding_choice
        )
        view.setTextColor(
            ContextCompat.getColor(
                this,
                if (selected) R.color.auth_brand else R.color.auth_foreground
            )
        )
    }

    private fun setSubjectSelected(view: TextView, selected: Boolean) {
        view.setBackgroundResource(
            if (selected) R.drawable.bg_onboarding_subject_selected
            else R.drawable.bg_onboarding_subject
        )
        view.setTextColor(
            ContextCompat.getColor(
                this,
                if (selected) R.color.auth_brand else R.color.auth_foreground
            )
        )
    }

    private fun saveProfile() {
        val fullName = editFullName.text.toString().trim()
        if (fullName.isEmpty()) {
            Toast.makeText(this, R.string.profile_edit_error_fullname_empty, Toast.LENGTH_SHORT).show()
            return
        }

        val currentPass = editCurrentPassword.text.toString()
        val newPass = editNewPassword.text.toString()
        val confirmPass = editConfirmPassword.text.toString()

        if (currentPass.isNotEmpty() || newPass.isNotEmpty() || confirmPass.isNotEmpty()) {
            if (currentPass.isEmpty()) {
                Toast.makeText(this, R.string.profile_edit_error_current_password_empty, Toast.LENGTH_SHORT).show()
                return
            }
            if (!PasswordHasher.matches(currentPass, user.password)) {
                Toast.makeText(this, R.string.profile_edit_error_current_password_wrong, Toast.LENGTH_SHORT).show()
                return
            }
            if (newPass.length < 6) {
                Toast.makeText(this, R.string.profile_edit_error_new_password_short, Toast.LENGTH_SHORT).show()
                return
            }
            if (newPass != confirmPass) {
                Toast.makeText(this, R.string.profile_edit_error_confirm_mismatch, Toast.LENGTH_SHORT).show()
                return
            }
            user.password = PasswordHasher.hash(newPass)
        }

        user.fullName = fullName
        userDao.update(user)

        profile.level = selectedLevel
        profile.subjects = selectedSubjects.joinToString(",")
        profile.style = selectedStyle
        profileDao.update(profile)

        Toast.makeText(this, R.string.profile_edit_success, Toast.LENGTH_SHORT).show()
        setResult(RESULT_OK)
        finish()
    }

    private fun String?.isNullBlank(): Boolean {
        return this.isNullOrEmpty() || this.trim().isEmpty()
    }

    private fun String?.isNullEmpty(): Boolean {
        return this.isNullOrEmpty()
    }
}
