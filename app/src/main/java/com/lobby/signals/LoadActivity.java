package com.lobby.signals;

import android.animation.*;
import android.app.*;
import android.content.*;
import android.content.Intent;
import android.content.res.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.media.*;
import android.net.*;
import android.net.Uri;
import android.os.*;
import android.os.Bundle;
import android.text.*;
import android.text.style.*;
import android.util.*;
import android.view.*;
import android.view.View.*;
import android.view.animation.*;
import android.webkit.*;
import android.widget.*;
import androidx.annotation.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.firebase.FirebaseApp;
import com.lobby.signals.databinding.*;
import java.io.*;
import java.io.InputStream;
import java.text.*;
import java.util.*;
import java.util.Timer;
import java.util.TimerTask;
import java.util.regex.*;
import org.json.*;

public class LoadActivity extends AppCompatActivity {
	
	private Timer _timer = new Timer();
	
	private LoadBinding binding;
	
	private TimerTask t;
	private Intent i = new Intent();
	
	@Override
	protected void onCreate(Bundle _savedInstanceState) {
		super.onCreate(_savedInstanceState);
		binding = LoadBinding.inflate(getLayoutInflater());
		setContentView(binding.getRoot());
		initialize(_savedInstanceState);
		FirebaseApp.initializeApp(this);
		initializeLogic();
	}
	
	private void initialize(Bundle _savedInstanceState) {
		setSupportActionBar(binding.Toolbar);
		getSupportActionBar().setDisplayHomeAsUpEnabled(true);
		getSupportActionBar().setHomeButtonEnabled(true);
		binding.Toolbar.setNavigationOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View _v) {
				onBackPressed();
			}
		});
	}
	
	private void initializeLogic() {
		if (getSupportActionBar() != null) {
			getSupportActionBar().hide();
		}
		animateStartupIcon(binding.circleimageview1);
		t = new TimerTask() {
			@Override
			public void run() {
				runOnUiThread(new Runnable() {
					@Override
					public void run() {
						i.setClass(getApplicationContext(), MainActivity.class);
						startActivity(i);
						finish();
					}
				});
			}
		};
		_timer.schedule(t, (int)(4500));
	}
	
	@Override
	public void onBackPressed() {
		
	}
	public void _kk() {
		
	}
	private void animateStartupIcon(final android.widget.ImageView icon) {
		if (icon == null) return;
		
		icon.setVisibility(android.view.View.VISIBLE);
		icon.setAlpha(0f);
		icon.setScaleX(0.45f);
		icon.setScaleY(0.45f);
		icon.setRotation(-12f);
		icon.setTranslationY(35f);
		
		android.animation.AnimatorSet entrance =
		new android.animation.AnimatorSet();
		
		android.animation.ObjectAnimator fade =
		android.animation.ObjectAnimator.ofFloat(
		icon, "alpha", 0f, 1f
		);
		
		android.animation.ObjectAnimator zoomX =
		android.animation.ObjectAnimator.ofFloat(
		icon, "scaleX", 0.45f, 1.12f, 1f
		);
		
		android.animation.ObjectAnimator zoomY =
		android.animation.ObjectAnimator.ofFloat(
		icon, "scaleY", 0.45f, 1.12f, 1f
		);
		
		android.animation.ObjectAnimator rotate =
		android.animation.ObjectAnimator.ofFloat(
		icon, "rotation", -12f, 5f, 0f
		);
		
		android.animation.ObjectAnimator rise =
		android.animation.ObjectAnimator.ofFloat(
		icon, "translationY", 35f, -5f, 0f
		);
		
		entrance.playTogether(fade, zoomX, zoomY, rotate, rise);
		entrance.setDuration(1400);
		entrance.setInterpolator(
		new android.view.animation.OvershootInterpolator(1.1f)
		);
		
		entrance.start();
		
		entrance.addListener(
		new android.animation.AnimatorListenerAdapter() {
			@Override
			public void onAnimationEnd(
			android.animation.Animator animation
			) {
				android.view.animation.Animation pulse =
				new android.view.animation.ScaleAnimation(
				1f, 1.055f,
				1f, 1.055f,
				android.view.animation.Animation.RELATIVE_TO_SELF,
				0.5f,
				android.view.animation.Animation.RELATIVE_TO_SELF,
				0.5f
				);
				
				pulse.setDuration(900);
				pulse.setRepeatCount(
				android.view.animation.Animation.INFINITE
				);
				pulse.setRepeatMode(
				android.view.animation.Animation.REVERSE
				);
				pulse.setInterpolator(
				new android.view.animation.AccelerateDecelerateInterpolator()
				);
				
				icon.startAnimation(pulse);
			}
		}
		);
		
		
	}
	
}