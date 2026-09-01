package com.grocerygirlfall.app.ui.activity

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayoutMediator
import com.grocerygirlfall.app.R
import com.grocerygirlfall.app.databinding.ActivityIntroBinding
import com.grocerygirlfall.app.databinding.ItemIntroSlideBinding
import com.grocerygirlfall.app.util.PreferenceManager

class IntroActivity : AppCompatActivity() {

    private lateinit var binding: ActivityIntroBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        binding = ActivityIntroBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val slides = listOf(
            IntroSlide(
                getString(R.string.intro_welcome_title),
                getString(R.string.intro_welcome_desc),
                R.drawable.ic_avatar
            ),
            IntroSlide(
                getString(R.string.intro_level_title),
                getString(R.string.intro_level_desc),
                R.drawable.ic_flame
            ),
            IntroSlide(
                getString(R.string.intro_quests_title),
                getString(R.string.intro_quests_desc),
                R.drawable.ic_quest
            ),
            IntroSlide(
                getString(R.string.intro_tools_title),
                getString(R.string.intro_tools_desc),
                R.drawable.ic_more_vert
            ),
            IntroSlide(
                getString(R.string.intro_ready_title),
                getString(R.string.intro_ready_desc),
                R.drawable.ic_trophy
            )
        )

        val adapter = IntroAdapter(slides)
        binding.viewPagerIntro.adapter = adapter

        TabLayoutMediator(binding.tabLayoutIndicator, binding.viewPagerIntro) { _, _ -> }.attach()

        binding.viewPagerIntro.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                if (position == slides.size - 1) {
                    binding.buttonNext.setText(R.string.intro_start)
                } else {
                    binding.buttonNext.setText(R.string.intro_next)
                }
            }
        })

        binding.buttonNext.setOnClickListener {
            if (binding.viewPagerIntro.currentItem < slides.size - 1) {
                binding.viewPagerIntro.currentItem += 1
            } else {
                finishIntro()
            }
        }
    }

    private fun finishIntro() {
        PreferenceManager.getInstance(this).setFirstRunCompleted()
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    data class IntroSlide(val title: String, val desc: String, val iconRes: Int)

    class IntroAdapter(private val slides: List<IntroSlide>) : RecyclerView.Adapter<IntroAdapter.ViewHolder>() {
        class ViewHolder(val binding: ItemIntroSlideBinding) : RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val b = ItemIntroSlideBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ViewHolder(b)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val slide = slides[position]
            holder.binding.textIntroTitle.text = slide.title
            holder.binding.textIntroDesc.text = slide.desc
            holder.binding.imageIntro.setImageResource(slide.iconRes)
        }

        override fun getItemCount() = slides.size
    }
}
