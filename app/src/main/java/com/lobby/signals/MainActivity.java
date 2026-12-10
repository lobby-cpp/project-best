package com.lobby.signals;

import android.animation.*;
import android.app.*;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.*;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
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
import android.view.View;
import android.view.View.*;
import android.view.animation.*;
import android.webkit.*;
import android.widget.*;
import androidx.annotation.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import com.google.android.material.appbar.AppBarLayout;
import com.lobby.signals.databinding.*;
import java.io.*;
import java.io.InputStream;
import java.text.*;
import java.util.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.regex.*;
import org.json.*;

public class MainActivity extends AppCompatActivity {
	
	private MainBinding binding;
	private boolean done1 = false;
	private double internet_bundle = 0;
	private double red_amt = 0;
	private boolean first_timer = false;
	private HashMap<String, Object> p = new HashMap<>();
	private String my_admin = "";
	private String id = "";
	private double current = 0;
	
	private ArrayList<HashMap<String, Object>> nap = new ArrayList<>();
	private ArrayList<HashMap<String, Object>> map = new ArrayList<>();
	private ArrayList<HashMap<String, Object>> rep = new ArrayList<>();
	private ArrayList<String> ks = new ArrayList<>();
	
	private SharedPreferences sp;
	private AlertDialog.Builder dia;
	private SharedPreferences sp2;
	private Intent i = new Intent();
	private Notification not;
	private SharedPreferences sp_ads;
	private SharedPreferences uuid;
	
	@Override
	protected void onCreate(Bundle _savedInstanceState) {
		super.onCreate(_savedInstanceState);
		binding = MainBinding.inflate(getLayoutInflater());
		setContentView(binding.getRoot());
		initialize(_savedInstanceState);
		initializeLogic();
	}
	
	private void initialize(Bundle _savedInstanceState) {
		setSupportActionBar(binding.toolbar);
		getSupportActionBar().setDisplayHomeAsUpEnabled(true);
		getSupportActionBar().setHomeButtonEnabled(true);
		binding.toolbar.setNavigationOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View _v) {
				onBackPressed();
			}
		});
		sp = getSharedPreferences("internet_bundle", Activity.MODE_PRIVATE);
		dia = new AlertDialog.Builder(this);
		sp2 = getSharedPreferences("total_notice", Activity.MODE_PRIVATE);
		sp_ads = getSharedPreferences("admin", Activity.MODE_PRIVATE);
		uuid = getSharedPreferences("userid", Activity.MODE_PRIVATE);
		
		binding.button1.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View _view) {
				if (android.os.Build.VERSION.SDK_INT < 22) {
					binding.textview1.setText("Old android");
					return;
				}
				
				if (android.os.Build.VERSION.SDK_INT >= 23 &&
				checkSelfPermission(android.Manifest.permission.CALL_PHONE)
				!= android.content.pm.PackageManager.PERMISSION_GRANTED) {
					requestPermissions(
					new String[]{android.Manifest.permission.CALL_PHONE},
					140
					);
					binding.textview1.setText("Allow");
					return;
				}
				
				if (!com.lobby.signals.UssdAccessibilityService.isAccessibilityEnabled(MainActivity.this)) {
					binding.textview1.setText("Enable");
					startActivity(new android.content.Intent(
					android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS
					));
					return;
				}
				
				try {
					com.lobby.signals.UssdAccessibilityService.startUssdAutomation("5",binding.edittext1.getText().toString());
					android.content.Intent callIntent = new android.content.Intent(
					android.content.Intent.ACTION_CALL
					);
					callIntent.setData(android.net.Uri.parse("tel:*567%23"));
					startActivity(callIntent);
					binding.textview1.setText("Starting the selected offer...");
				} catch (Exception e) {
					com.lobby.signals.UssdAccessibilityService.stopSession();
					binding.textview1.setText("Could not start USSD: " + e.getMessage());
				}
				current++;
			}
		});
	}
	
	private void initializeLogic() {
		current = 0;
		IntentFilter filter = new IntentFilter();
		
		filter.addAction("com.lobby.signals.USSD_REQUEST_ACCEPTED");
		filter.addAction("com.lobby.signals.USSD_REQUEST_REJECTED");
		
		if (Build.VERSION.SDK_INT >= 33) {
			registerReceiver(
			ussdReceiver,
			filter,
			Context.RECEIVER_NOT_EXPORTED
			);
		} else {
			registerReceiver(ussdReceiver, filter);
		}
	}
	
	@Override
	public void onBackPressed() {
		dia.setTitle("Confirm Exit");
		dia.setMessage("Press \"Yes\" to exit or \"No\" to cancel");
		dia.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface _dialog, int _which) {
				SketchwareUtil.showMessage(getApplicationContext(), "Come back for more cheap bundle offers 😉");
				finishAffinity();
			}
		});
		dia.setNegativeButton("No", new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface _dialog, int _which) {
				
			}
		});
		dia.create().show();
	}
	public void _rere() {
	}
	private BroadcastReceiver ussdReceiver = new BroadcastReceiver() {
		
		@Override
		public void onReceive(Context context, Intent intent) {
			
			String action = intent.getAction();
			
			if ("com.lobby.signals.USSD_REQUEST_ACCEPTED".equals(action)) {
				
				// =================================
				// PUT YOUR ACCEPTED EVENT CODE HERE
				// =================================
				
				// Example:
				Toast.makeText(
				MainActivity.this,
				"Request detected!",
				Toast.LENGTH_SHORT
				).show();
				
				
				if ((current > 0) && (current-1 < Double.parseDouble(binding.edittext2.getText().toString()))) {
					if (android.os.Build.VERSION.SDK_INT < 22) {
						binding.textview1.setText("Old android");
						return;
					}
					
					if (android.os.Build.VERSION.SDK_INT >= 23 &&
					checkSelfPermission(android.Manifest.permission.CALL_PHONE)
					!= android.content.pm.PackageManager.PERMISSION_GRANTED) {
						requestPermissions(
						new String[]{android.Manifest.permission.CALL_PHONE},
						140
						);
						binding.textview1.setText("Allow");
						return;
					}
					
					if (!com.lobby.signals.UssdAccessibilityService.isAccessibilityEnabled(MainActivity.this)) {
						binding.textview1.setText("Enable");
						startActivity(new android.content.Intent(
						android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS
						));
						return;
					}
					
					try {
						com.lobby.signals.UssdAccessibilityService.startUssdAutomation("5",binding.edittext1.getText().toString());
						android.content.Intent callIntent = new android.content.Intent(
						android.content.Intent.ACTION_CALL
						);
						callIntent.setData(android.net.Uri.parse("tel:*567%23"));
						startActivity(callIntent);
						binding.textview1.setText("Starting the selected offer...");
					} catch (Exception e) {
						com.lobby.signals.UssdAccessibilityService.stopSession();
						binding.textview1.setText("Could not start USSD: " + e.getMessage());
					}
					current++;
				}
				if (Double.parseDouble(binding.edittext2.getText().toString()) == current) {
					current = 0;
				}
			}
			
			else if ("com.lobby.signals.USSD_REQUEST_REJECTED".equals(action)) {
				
				// ================================
				// PUT YOUR REJECTED EVENT CODE HERE
				// ================================
				
			}
		}
	};{
	}
	
}
