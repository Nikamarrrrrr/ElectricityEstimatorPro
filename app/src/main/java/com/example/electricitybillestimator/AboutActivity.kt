package com.example.electricitybillestimator

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.example.electricitybillestimator.databinding.ActivityAboutBinding

class AboutActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAboutBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAboutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.title = getString(R.string.title_about)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        setupAboutContent()
    }

    private fun setupAboutContent() {
        // Use the values from strings.xml
        binding.tvFullName.text = getString(R.string.about_fullname)
        binding.tvStudentId.text = getString(R.string.about_student_id)
        binding.tvCourse.text = getString(R.string.about_course)
        binding.tvCopyright.text = getString(R.string.about_copyright)

        // Set clickable GitHub URL from strings.xml
        val githubUrl = getString(R.string.about_github_url)
        val displayText = getString(R.string.about_github_display)

        val spannableString = SpannableString(displayText)
        val clickableSpan = object : ClickableSpan() {
            override fun onClick(widget: View) {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(githubUrl))
                startActivity(intent)
            }
        }
        spannableString.setSpan(clickableSpan, 0, displayText.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        binding.tvGithubUrl.text = spannableString
        binding.tvGithubUrl.movementMethod = LinkMovementMethod.getInstance()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
