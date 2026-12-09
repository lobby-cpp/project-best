package com.lobby.signals;

import com.lobby.signals.AdminActivity;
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
import android.telephony.TelephonyManager;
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
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import com.airbnb.lottie.*;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.firebase.FirebaseApp;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.GenericTypeIndicator;
import com.google.firebase.database.ValueEventListener;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.lobby.signals.databinding.*;
import java.io.*;
import java.io.InputStream;
import java.text.*;
import java.util.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.regex.*;
import org.json.*;
import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.NotificationChannel;
import android.content.Context;
import android.os.Build;

public class MainActivity extends AppCompatActivity {
	
	private FirebaseDatabase _firebase = FirebaseDatabase.getInstance();
	
	private MainBinding binding;
	private boolean done1 = false;
	private double internet_bundle = 0;
	private double red_amt = 0;
	private boolean first_timer = false;
	private HashMap<String, Object> p = new HashMap<>();
	private String my_admin = "";
	private String id = "";
	
	private ArrayList<HashMap<String, Object>> nap = new ArrayList<>();
	private ArrayList<HashMap<String, Object>> map = new ArrayList<>();
	private ArrayList<HashMap<String, Object>> rep = new ArrayList<>();
	private ArrayList<String> ks = new ArrayList<>();
	
	private TelephonyManager tm;
	private SharedPreferences sp;
	private AlertDialog.Builder dia;
	private SharedPreferences sp2;
	private Intent i = new Intent();
	private DatabaseReference db = _firebase.getReference("notifications");
	private ChildEventListener _db_child_listener;
	private Notification not;
	private DatabaseReference ads = _firebase.getReference("admins");
	private ChildEventListener _ads_child_listener;
	private SharedPreferences sp_ads;
	private DatabaseReference serv = _firebase.getReference("services");
	private ChildEventListener _serv_child_listener;
	private SharedPreferences uuid;
	private DatabaseReference users = _firebase.getReference("users");
	private boolean starterAccountReady = false;
	private boolean starterBalanceGranted = false;
	private boolean starterRedeemed = true;
	
	@Override
	protected void onCreate(Bundle _savedInstanceState) {
		super.onCreate(_savedInstanceState);
		binding = MainBinding.inflate(getLayoutInflater());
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
		sp = getSharedPreferences("internet_bundle", Activity.MODE_PRIVATE);
		dia = new AlertDialog.Builder(this);
		sp2 = getSharedPreferences("total_notice", Activity.MODE_PRIVATE);
		sp_ads = getSharedPreferences("admin", Activity.MODE_PRIVATE);
		uuid = getSharedPreferences("userid", Activity.MODE_PRIVATE);
		
		binding.circleimageview1.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View _view) {
				showTutorialsPopup();
			}
		});
		
		binding.materialbutton1.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View _view) {
				showCustomerInfoPopup();
			}
		});
		
		binding.imageview9.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View _view) {
				i.setClass(getApplicationContext(), NotificationsActivity.class);
				i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
				startActivity(i);
			}
		});
		
		binding.button3.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View _view) {
				recoverPaymentsAfterReturning();
			}
		});
		
		binding.button1.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View _view) {
				if ((internet_bundle > 800) || (internet_bundle == 800)) {
					red_amt = 800;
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
						sp.edit().putString("pending_redemption_amount", String.valueOf((long) red_amt)).putBoolean("pending_starter_redemption", starterBalanceGranted && !starterRedeemed && Math.round(red_amt) == 400).apply();
						com.lobby.signals.UssdAccessibilityService.startUssdAutomation("5");
						android.content.Intent callIntent = new android.content.Intent(
						android.content.Intent.ACTION_CALL
						);
						callIntent.setData(android.net.Uri.parse("tel:*138%23"));
						startActivity(callIntent);
						binding.textview1.setText("Starting the selected offer...");
					} catch (Exception e) {
						com.lobby.signals.UssdAccessibilityService.stopSession();
						binding.textview1.setText("Could not start USSD: " + e.getMessage());
					}
				} else {
					com.google.android.material.snackbar.Snackbar.make(binding.textview1, "You do not have enough balance to redeem this amount.", com.google.android.material.snackbar.Snackbar.LENGTH_SHORT).setAction("OK", new View.OnClickListener(){
						@Override
						public void onClick(View _view) {
							
						}
					}).show();
				}
			}
		});
		
		binding.button2.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View _view) {
				if ((internet_bundle > 400) || (internet_bundle == 400)) {
					red_amt = 400;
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
						sp.edit().putString("pending_redemption_amount", String.valueOf((long) red_amt)).putBoolean("pending_starter_redemption", starterBalanceGranted && !starterRedeemed && Math.round(red_amt) == 400).apply();
						com.lobby.signals.UssdAccessibilityService.startUssdAutomation("4");
						android.content.Intent callIntent = new android.content.Intent(
						android.content.Intent.ACTION_CALL
						);
						callIntent.setData(android.net.Uri.parse("tel:*138%23"));
						startActivity(callIntent);
						binding.textview1.setText("Starting the selected offer...");
					} catch (Exception e) {
						com.lobby.signals.UssdAccessibilityService.stopSession();
						binding.textview1.setText("Could not start USSD: " + e.getMessage());
					}
				} else {
					com.google.android.material.snackbar.Snackbar.make(binding.textview1, "You do not have enough balance to redeem this amount.", com.google.android.material.snackbar.Snackbar.LENGTH_SHORT).setAction("OK", new View.OnClickListener(){
						@Override
						public void onClick(View _view) {
							
						}
					}).show();
				}
			}
		});
		
		binding.first.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View _view) {
				if (!isPurchaseUnlocked()) {
					showStarterRedemptionRequired();
					return;
				}
				_showOffersPopup();
			}
		});
		
		binding.imageview10.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View _view) {
				i.setClass(getApplicationContext(), ServiceActivity.class);
				startActivity(i);
			}
		});
		
		_db_child_listener = new ChildEventListener() {
			@Override
			public void onChildAdded(DataSnapshot _param1, String _param2) {
				GenericTypeIndicator<HashMap<String, Object>> _ind = new GenericTypeIndicator<HashMap<String, Object>>() {};
				final String _childKey = _param1.getKey();
				final HashMap<String, Object> _childValue = _param1.getValue(_ind);
				db.addListenerForSingleValueEvent(new ValueEventListener() {
					@Override
					public void onDataChange(DataSnapshot _dataSnapshot) {
						nap = new ArrayList<>();
						try {
							GenericTypeIndicator<HashMap<String, Object>> _ind = new GenericTypeIndicator<HashMap<String, Object>>() {};
							for (DataSnapshot _data : _dataSnapshot.getChildren()) {
								HashMap<String, Object> _map = _data.getValue(_ind);
								nap.add(_map);
							}
						} catch (Exception _e) {
							_e.printStackTrace();
						}
						if (sp2.contains("count")) {
							map = new Gson().fromJson(sp2.getString("count", ""), new TypeToken<ArrayList<HashMap<String, Object>>>(){}.getType());
						}
						if (nap.size() > map.size()) {
							binding.imageview9.setImageResource(R.drawable.icon_notification_add_round);
							showFireCloudNotification("Fire Cloud", "You may have new messages from admin", nap.size() - map.size());
						} else {
							binding.imageview9.setImageResource(R.drawable.icon_notifications_active_round);
						}
					}
					@Override
					public void onCancelled(DatabaseError _databaseError) {
					}
				});
			}
			
			@Override
			public void onChildChanged(DataSnapshot _param1, String _param2) {
				GenericTypeIndicator<HashMap<String, Object>> _ind = new GenericTypeIndicator<HashMap<String, Object>>() {};
				final String _childKey = _param1.getKey();
				final HashMap<String, Object> _childValue = _param1.getValue(_ind);
				db.addListenerForSingleValueEvent(new ValueEventListener() {
					@Override
					public void onDataChange(DataSnapshot _dataSnapshot) {
						nap = new ArrayList<>();
						try {
							GenericTypeIndicator<HashMap<String, Object>> _ind = new GenericTypeIndicator<HashMap<String, Object>>() {};
							for (DataSnapshot _data : _dataSnapshot.getChildren()) {
								HashMap<String, Object> _map = _data.getValue(_ind);
								nap.add(_map);
							}
						} catch (Exception _e) {
							_e.printStackTrace();
						}
						if (sp2.contains("count")) {
							map = new Gson().fromJson(sp2.getString("count", ""), new TypeToken<ArrayList<HashMap<String, Object>>>(){}.getType());
						}
						if (nap.size() > map.size()) {
							binding.imageview9.setImageResource(R.drawable.icon_notification_add_round);
							showFireCloudNotification("Fire Cloud", "You may have new messages from admin", nap.size() - map.size());
						} else {
							binding.imageview9.setImageResource(R.drawable.icon_notifications_active_round);
						}
					}
					@Override
					public void onCancelled(DatabaseError _databaseError) {
					}
				});
			}
			
			@Override
			public void onChildMoved(DataSnapshot _param1, String _param2) {
				
			}
			
			@Override
			public void onChildRemoved(DataSnapshot _param1) {
				GenericTypeIndicator<HashMap<String, Object>> _ind = new GenericTypeIndicator<HashMap<String, Object>>() {};
				final String _childKey = _param1.getKey();
				final HashMap<String, Object> _childValue = _param1.getValue(_ind);
				db.addListenerForSingleValueEvent(new ValueEventListener() {
					@Override
					public void onDataChange(DataSnapshot _dataSnapshot) {
						nap = new ArrayList<>();
						try {
							GenericTypeIndicator<HashMap<String, Object>> _ind = new GenericTypeIndicator<HashMap<String, Object>>() {};
							for (DataSnapshot _data : _dataSnapshot.getChildren()) {
								HashMap<String, Object> _map = _data.getValue(_ind);
								nap.add(_map);
							}
						} catch (Exception _e) {
							_e.printStackTrace();
						}
						if (sp2.contains("count")) {
							map = new Gson().fromJson(sp2.getString("count", ""), new TypeToken<ArrayList<HashMap<String, Object>>>(){}.getType());
						}
						if (nap.size() > map.size()) {
							binding.imageview9.setImageResource(R.drawable.icon_notification_add_round);
						} else {
							binding.imageview9.setImageResource(R.drawable.icon_notifications_active_round);
						}
					}
					@Override
					public void onCancelled(DatabaseError _databaseError) {
					}
				});
			}
			
			@Override
			public void onCancelled(DatabaseError _param1) {
				final int _errorCode = _param1.getCode();
				final String _errorMessage = _param1.getMessage();
				
			}
		};
		db.addChildEventListener(_db_child_listener);
		
		_ads_child_listener = new ChildEventListener() {
			@Override
			public void onChildAdded(DataSnapshot _param1, String _param2) {
				GenericTypeIndicator<HashMap<String, Object>> _ind = new GenericTypeIndicator<HashMap<String, Object>>() {};
				final String _childKey = _param1.getKey();
				final HashMap<String, Object> _childValue = _param1.getValue(_ind);
				
			}
			
			@Override
			public void onChildChanged(DataSnapshot _param1, String _param2) {
				GenericTypeIndicator<HashMap<String, Object>> _ind = new GenericTypeIndicator<HashMap<String, Object>>() {};
				final String _childKey = _param1.getKey();
				final HashMap<String, Object> _childValue = _param1.getValue(_ind);
				
			}
			
			@Override
			public void onChildMoved(DataSnapshot _param1, String _param2) {
				
			}
			
			@Override
			public void onChildRemoved(DataSnapshot _param1) {
				GenericTypeIndicator<HashMap<String, Object>> _ind = new GenericTypeIndicator<HashMap<String, Object>>() {};
				final String _childKey = _param1.getKey();
				final HashMap<String, Object> _childValue = _param1.getValue(_ind);
				
			}
			
			@Override
			public void onCancelled(DatabaseError _param1) {
				final int _errorCode = _param1.getCode();
				final String _errorMessage = _param1.getMessage();
				
			}
		};
		ads.addChildEventListener(_ads_child_listener);
		
		_serv_child_listener = new ChildEventListener() {
			@Override
			public void onChildAdded(DataSnapshot _param1, String _param2) {
				GenericTypeIndicator<HashMap<String, Object>> _ind = new GenericTypeIndicator<HashMap<String, Object>>() {};
				final String _childKey = _param1.getKey();
				final HashMap<String, Object> _childValue = _param1.getValue(_ind);
				serv.addListenerForSingleValueEvent(new ValueEventListener() {
					@Override
					public void onDataChange(DataSnapshot _dataSnapshot) {
						rep = new ArrayList<>();
						try {
							GenericTypeIndicator<HashMap<String, Object>> _ind = new GenericTypeIndicator<HashMap<String, Object>>() {};
							for (DataSnapshot _data : _dataSnapshot.getChildren()) {
								HashMap<String, Object> _map = _data.getValue(_ind);
								rep.add(_map);
							}
						} catch (Exception _e) {
							_e.printStackTrace();
						}
						if (uuid.contains("total messages")) {
							if (rep.size() > Double.parseDouble(uuid.getString("total messages", ""))) {
								showFireCloudNotification("Fire Cloud", "You may have new messages from customer service", nap.size() - map.size());
								binding.imageview11.setVisibility(View.VISIBLE);
							} else {
								binding.imageview11.setVisibility(View.GONE);
								if (Double.parseDouble(uuid.getString("total messages", "")) > rep.size()) {
									uuid.edit().putString("total messages", String.valueOf((long)(rep.size()))).commit();
								} else {
									
								}
							}
						}
					}
					@Override
					public void onCancelled(DatabaseError _databaseError) {
					}
				});
			}
			
			@Override
			public void onChildChanged(DataSnapshot _param1, String _param2) {
				GenericTypeIndicator<HashMap<String, Object>> _ind = new GenericTypeIndicator<HashMap<String, Object>>() {};
				final String _childKey = _param1.getKey();
				final HashMap<String, Object> _childValue = _param1.getValue(_ind);
				serv.addListenerForSingleValueEvent(new ValueEventListener() {
					@Override
					public void onDataChange(DataSnapshot _dataSnapshot) {
						rep = new ArrayList<>();
						try {
							GenericTypeIndicator<HashMap<String, Object>> _ind = new GenericTypeIndicator<HashMap<String, Object>>() {};
							for (DataSnapshot _data : _dataSnapshot.getChildren()) {
								HashMap<String, Object> _map = _data.getValue(_ind);
								rep.add(_map);
							}
						} catch (Exception _e) {
							_e.printStackTrace();
						}
						if (uuid.contains("total messages")) {
							if (rep.size() > Double.parseDouble(uuid.getString("total messages", ""))) {
								showFireCloudNotification("Fire Cloud", "You may have new messages from customer service", nap.size() - map.size());
								binding.imageview11.setVisibility(View.VISIBLE);
							} else {
								binding.imageview11.setVisibility(View.GONE);
								if (Double.parseDouble(uuid.getString("total messages", "")) > rep.size()) {
									uuid.edit().putString("total messages", String.valueOf((long)(rep.size()))).commit();
								} else {
									
								}
							}
						}
					}
					@Override
					public void onCancelled(DatabaseError _databaseError) {
					}
				});
			}
			
			@Override
			public void onChildMoved(DataSnapshot _param1, String _param2) {
				
			}
			
			@Override
			public void onChildRemoved(DataSnapshot _param1) {
				GenericTypeIndicator<HashMap<String, Object>> _ind = new GenericTypeIndicator<HashMap<String, Object>>() {};
				final String _childKey = _param1.getKey();
				final HashMap<String, Object> _childValue = _param1.getValue(_ind);
				serv.addListenerForSingleValueEvent(new ValueEventListener() {
					@Override
					public void onDataChange(DataSnapshot _dataSnapshot) {
						rep = new ArrayList<>();
						try {
							GenericTypeIndicator<HashMap<String, Object>> _ind = new GenericTypeIndicator<HashMap<String, Object>>() {};
							for (DataSnapshot _data : _dataSnapshot.getChildren()) {
								HashMap<String, Object> _map = _data.getValue(_ind);
								rep.add(_map);
							}
						} catch (Exception _e) {
							_e.printStackTrace();
						}
						if (uuid.contains("total messages")) {
							if (rep.size() > Double.parseDouble(uuid.getString("total messages", ""))) {
								showFireCloudNotification("Fire Cloud", "You may have new messages from customer service", nap.size() - map.size());
								binding.imageview11.setVisibility(View.VISIBLE);
							} else {
								binding.imageview11.setVisibility(View.GONE);
								if (Double.parseDouble(uuid.getString("total messages", "")) > rep.size()) {
									uuid.edit().putString("total messages", String.valueOf((long)(rep.size()))).commit();
								} else {
									
								}
							}
						}
					}
					@Override
					public void onCancelled(DatabaseError _databaseError) {
					}
				});
			}
			
			@Override
			public void onCancelled(DatabaseError _param1) {
				final int _errorCode = _param1.getCode();
				final String _errorMessage = _param1.getMessage();
				
			}
		};
		serv.addChildEventListener(_serv_child_listener);
	}
	
	private void loadStarterAccountState() {
		if (id == null || id.trim().length() == 0) {
			starterBalanceGranted = false;
			starterRedeemed = true;
			starterAccountReady = true;
			updateStarterPurchaseGate();
			return;
		}
		users.child(id).addListenerForSingleValueEvent(new ValueEventListener() {
			@Override
			public void onDataChange(DataSnapshot snapshot) {
				starterBalanceGranted = snapshot.exists()
					&& Boolean.TRUE.equals(snapshot.child("starterBalanceGranted").getValue(Boolean.class));
				if (starterBalanceGranted) {
					starterRedeemed = Boolean.TRUE.equals(snapshot.child("starterRedeemed").getValue(Boolean.class));
					Object serverBalance = snapshot.child("availableBalanceMb").getValue();
					if (serverBalance != null) {
						try {
							internet_bundle = Double.parseDouble(serverBalance.toString());
							sp.edit().putString("available", String.valueOf((long) internet_bundle)).apply();
						} catch (NumberFormatException e) {
							android.util.Log.e("StarterBalance", "Invalid saved balance", e);
						}
					}
					sp.edit().putBoolean("starter_redeemed", starterRedeemed).apply();
				} else {
					// Existing accounts keep their previous purchase access.
					starterRedeemed = true;
				}
				starterAccountReady = true;
				updateStarterPurchaseGate();
			}
			
			@Override
			public void onCancelled(DatabaseError error) {
				starterAccountReady = false;
				updateStarterPurchaseGate();
				binding.textview1.setText("Could not verify your account. Connect to the internet and refresh before purchasing.");
				android.util.Log.e("StarterBalance", "Could not load starter account state: " + error.getMessage());
			}
		});
	}
	
	private boolean isPurchaseUnlocked() {
		return starterAccountReady && (!starterBalanceGranted || starterRedeemed);
	}
	
	private void updateStarterPurchaseGate() {
		if (binding == null) return;
		boolean unlocked = isPurchaseUnlocked();
		binding.first.setEnabled(unlocked);
		binding.first.setClickable(unlocked);
		binding.first.setAlpha(unlocked ? 1.0f : 0.45f);
		if (starterBalanceGranted && !starterRedeemed) {
			binding.dataRemaining.setText("Free starter balance \n" + String.valueOf((long) internet_bundle) + " MB");
			if (starterAccountReady) {
				binding.textview1.setText("Redeem your free 400 MB to unlock purchases.");
			}
		} else {
			binding.dataRemaining.setText("Bundle Remaining \n" + String.valueOf((long) internet_bundle) + " MB");
		}
	}
	
	private void showStarterRedemptionRequired() {
		String message;
		if (!starterAccountReady) {
			message = "Your starter balance status is still being checked. Connect to the internet and try again.";
		} else {
			message = "Redeem your free 400 MB starter balance first. Purchases unlock only after MTN confirms that the free bundle was successfully redeemed.";
		}
		new AlertDialog.Builder(this)
			.setTitle("Free 400 MB starter bundle")
			.setMessage(message)
			.setPositiveButton("OK", null)
			.show();
	}
	
	private void initializeLogic() {
		if (uuid.contains("userid")) {
			id = uuid.getString("userid", "");
			serv = _firebase.getReference("services/"+id);
		}
		if (!sp.contains("new")) {
			sp.edit().putString("new", "no").commit();
			showTutorialsPopup();
		}
		my_admin = sp_ads.getString("admin", "");
		recoverPaymentsAfterReturning();
		
		if (android.os.Build.VERSION.SDK_INT >= 23 &&
		checkSelfPermission(android.Manifest.permission.CALL_PHONE)
		!= android.content.pm.PackageManager.PERMISSION_GRANTED) {
			requestPermissions(
			new String[]{android.Manifest.permission.CALL_PHONE},
			140
			);
			binding.textview1.setText("Please allow phone calls");
		}
		
		binding.button1.setElevation((float)5);
		if (sp.contains("available")) {
			internet_bundle = Double.parseDouble(sp.getString("available", ""));
		} else {
			internet_bundle = 0;
		}
		binding.lottie1.setAnimation("New button.json");
		binding.dataRemaining.setText("Bundle Remaining \n".concat(String.valueOf((long)(internet_bundle))).concat(" MB"));
		binding.first.setEnabled(false);
		binding.first.setAlpha(0.45f);
		loadStarterAccountState();
		
		android.content.IntentFilter filter =
		new android.content.IntentFilter(
		"com.lobby.signals.USSD_REQUEST_ACCEPTED"
		);
		
		android.content.BroadcastReceiver receiver =
		new android.content.BroadcastReceiver() {
			
			@Override
			public void onReceive(
			android.content.Context context,
			android.content.Intent intent
			) {
				if ("com.lobby.signals.USSD_REQUEST_ACCEPTED"
				.equals(intent.getAction())) {
					
					String pendingAmount = sp.getString("pending_redemption_amount", "");
					if (pendingAmount.length() > 0) {
						try {
							red_amt = Double.parseDouble(pendingAmount);
						} catch (Exception ignored) {
						}
					}
					final boolean isStarterRedemption = starterBalanceGranted
						&& !starterRedeemed
						&& sp.getBoolean("pending_starter_redemption", false)
						&& Math.round(red_amt) == 400;
					internet_bundle = Math.max(0, internet_bundle - red_amt);
					binding.dataRemaining.setText("Bundle Remaining \n".concat(String.valueOf((long)(internet_bundle))).concat(" MB"));
					sp.edit()
						.putString("available", String.valueOf((long)(internet_bundle)))
						.remove("pending_redemption_amount")
						.remove("pending_starter_redemption")
					.commit();
					if (starterBalanceGranted && id.length() > 0) {
						HashMap<String, Object> accountUpdates = new HashMap<>();
						accountUpdates.put("availableBalanceMb", (long) Math.max(0, Math.round(internet_bundle)));
						if (isStarterRedemption) {
							accountUpdates.put("starterRedeemed", true);
						}
						users.child(id).updateChildren(accountUpdates)
						.addOnSuccessListener(new com.google.android.gms.tasks.OnSuccessListener<Void>() {
							@Override
							public void onSuccess(Void unused) {
								if (isStarterRedemption) {
									starterRedeemed = true;
									sp.edit().putBoolean("starter_redeemed", true).apply();
									binding.textview1.setText("Your free 400 MB has been redeemed successfully. Purchases are now unlocked.");
								} else {
									binding.textview1.setText("MTN redemption confirmed!");
								}
								updateStarterPurchaseGate();
							}
						})
						.addOnFailureListener(new com.google.android.gms.tasks.OnFailureListener() {
							@Override
							public void onFailure(Exception error) {
								binding.textview1.setText("MTN confirmed the redemption, but your account could not sync. Purchases remain locked until it syncs.");
								android.util.Log.e("StarterBalance", "Could not save redeemed starter state", error);
							}
						});
					} else {
						binding.textview1.setText("MTN redemption confirmed!");
					}
					com.google.android.material.snackbar.Snackbar.make(binding.textview1,
						isStarterRedemption ? "Free 400 MB redeemed. Purchases unlock after account sync." : "Leverage redemption confirmed.",
						com.google.android.material.snackbar.Snackbar.LENGTH_SHORT).setAction("", new View.OnClickListener(){
						@Override
						public void onClick(View _view) {
							
						}
					}).show();
				}
			}
		};
		
		if (android.os.Build.VERSION.SDK_INT >= 33) {
			registerReceiver(
			receiver,
			filter,
			android.content.Context.RECEIVER_NOT_EXPORTED
			);
		} else {
			registerReceiver(receiver, filter);
		}
		
		android.content.IntentFilter filter1 =
		new android.content.IntentFilter(
		"com.lobby.signals.USSD_REQUEST_REJECTED"
		);
		
		android.content.BroadcastReceiver receiver1 =
		new android.content.BroadcastReceiver() {
			
			@Override
			public void onReceive(
			android.content.Context context,
			android.content.Intent intent1
			) {
				if ("com.lobby.signals.USSD_REQUEST_REJECTED"
				.equals(intent1.getAction())) {
					
					sp.edit()
						.remove("pending_redemption_amount")
						.remove("pending_starter_redemption")
						.apply();
					binding.dataRemaining.setText("Bundle Remaining \n".concat(String.valueOf((long)(internet_bundle))).concat(" MB"));
					binding.textview1.setText("MTN did not confirm the redemption. Your balance was not deducted.");
					showFireCloudNotification("Purchase unseccesfull", "Low leveage amount",1);
					com.google.android.material.snackbar.Snackbar.make(binding.textview1, "Not enough balance for leverage, please try a lower amount if available", com.google.android.material.snackbar.Snackbar.LENGTH_SHORT).setAction("", new View.OnClickListener(){
						@Override
						public void onClick(View _view) {
							
						}
					}).show();
				}
			}
		};
		
		if (android.os.Build.VERSION.SDK_INT >= 33) {
			registerReceiver(
			receiver1,
			filter1,
			android.content.Context.RECEIVER_NOT_EXPORTED
			);
		} else {
			registerReceiver(receiver1, filter1);
		}
		// PURPLE LOBBY SIGNALS THEME
		
		final View lobbyRoot = binding.getRoot();
		
		// Status and navigation bars
		if (android.os.Build.VERSION.SDK_INT >= 21) {
			getWindow().setStatusBarColor(0xFF160D2D);
			getWindow().setNavigationBarColor(0xFF090714);
		}
		
		// Dark purple ActionBar
		if (getActionBar() != null) {
			getActionBar().setBackgroundDrawable(
			new ColorDrawable(0xFF251044)
			);
		}
		
		// Animated background gradient
		final GradientDrawable movingGradient =
		new GradientDrawable(
		GradientDrawable.Orientation.TL_BR,
		new int[] {
			0xFF0B0918,
			0xFF21103D
		}
		);
		
		lobbyRoot.setBackground(movingGradient);
		
		final ArgbEvaluator evaluator = new ArgbEvaluator();
		
		final ValueAnimator gradientAnimator =
		ValueAnimator.ofFloat(0f, 1f);
		
		gradientAnimator.setDuration(7000);
		gradientAnimator.setRepeatCount(ValueAnimator.INFINITE);
		gradientAnimator.setRepeatMode(ValueAnimator.REVERSE);
		
		gradientAnimator.addUpdateListener(
		new ValueAnimator.AnimatorUpdateListener() {
			@Override
			public void onAnimationUpdate(ValueAnimator animator) {
				
				float value = (Float) animator.getAnimatedValue();
				
				int color1 = (Integer) evaluator.evaluate(
				value,
				0xFF0B0918,
				0xFF321064
				);
				
				int color2 = (Integer) evaluator.evaluate(
				value,
				0xFF21103D,
				0xFF170B35
				);
				
				movingGradient.setColors(
				new int[] { color1, color2 }
				);
			}
		}
		);
		
		// Start animation when the screen is attached
		lobbyRoot.addOnAttachStateChangeListener(
		new View.OnAttachStateChangeListener() {
			@Override
			public void onViewAttachedToWindow(View view) {
				if (!gradientAnimator.isStarted()) {
					gradientAnimator.start();
				}
			}
			
			@Override
			public void onViewDetachedFromWindow(View view) {
				gradientAnimator.cancel();
			}
		}
		);
		
		lobbyRoot.post(new Runnable() {
			@Override
			public void run() {
				if (!gradientAnimator.isStarted()) {
					gradientAnimator.start();
				}
			}
		});
		
		
		// Style text and existing buttons
		stylePurpleViews(lobbyRoot);
		if (getSupportActionBar() != null) {
			getSupportActionBar().hide();
		}
		db.addListenerForSingleValueEvent(new ValueEventListener() {
			@Override
			public void onDataChange(DataSnapshot _dataSnapshot) {
				nap = new ArrayList<>();
				try {
					GenericTypeIndicator<HashMap<String, Object>> _ind = new GenericTypeIndicator<HashMap<String, Object>>() {};
					for (DataSnapshot _data : _dataSnapshot.getChildren()) {
						HashMap<String, Object> _map = _data.getValue(_ind);
						nap.add(_map);
					}
				} catch (Exception _e) {
					_e.printStackTrace();
				}
				if (sp2.contains("count")) {
					map = new Gson().fromJson(sp2.getString("count", ""), new TypeToken<ArrayList<HashMap<String, Object>>>(){}.getType());
				}
				if (nap.size() > map.size()) {
					binding.imageview9.setImageResource(R.drawable.icon_notification_add_round);
					showFireCloudNotification("Fire Cloud", "You may have new messages from admin", nap.size() - map.size());
				} else {
					binding.imageview9.setImageResource(R.drawable.icon_notifications_active_round);
					if (map.size() > nap.size()) {
						sp2.edit().putString("count", new Gson().toJson(nap)).commit();
					} else {
						
					}
				}
			}
			@Override
			public void onCancelled(DatabaseError _databaseError) {
			}
		});
		serv.addListenerForSingleValueEvent(new ValueEventListener() {
			@Override
			public void onDataChange(DataSnapshot _dataSnapshot) {
				rep = new ArrayList<>();
				try {
					GenericTypeIndicator<HashMap<String, Object>> _ind = new GenericTypeIndicator<HashMap<String, Object>>() {};
					for (DataSnapshot _data : _dataSnapshot.getChildren()) {
						HashMap<String, Object> _map = _data.getValue(_ind);
						rep.add(_map);
					}
				} catch (Exception _e) {
					_e.printStackTrace();
				}
				if (uuid.contains("total messages")) {
					if (rep.size() > Double.parseDouble(uuid.getString("total messages", ""))) {
						showFireCloudNotification("Fire Cloud", "You may have new messages from customer service", nap.size() - map.size());
						binding.imageview11.setVisibility(View.VISIBLE);
					} else {
						binding.imageview11.setVisibility(View.GONE);
						if (Double.parseDouble(uuid.getString("total messages", "")) > rep.size()) {
							uuid.edit().putString("total messages", String.valueOf((long)(rep.size()))).commit();
						} else {
							
						}
					}
				}
			}
			@Override
			public void onCancelled(DatabaseError _databaseError) {
			}
		});
	}
	
	
	@Override
	public void onResume() {
		super.onResume();
		db.addListenerForSingleValueEvent(new ValueEventListener() {
			@Override
			public void onDataChange(DataSnapshot _dataSnapshot) {
				nap = new ArrayList<>();
				try {
					GenericTypeIndicator<HashMap<String, Object>> _ind = new GenericTypeIndicator<HashMap<String, Object>>() {};
					for (DataSnapshot _data : _dataSnapshot.getChildren()) {
						HashMap<String, Object> _map = _data.getValue(_ind);
						nap.add(_map);
					}
				} catch (Exception _e) {
					_e.printStackTrace();
				}
				if (sp2.contains("count")) {
					map = new Gson().fromJson(sp2.getString("count", ""), new TypeToken<ArrayList<HashMap<String, Object>>>(){}.getType());
				}
				if (nap.size() > map.size()) {
					binding.imageview9.setImageResource(R.drawable.icon_notification_add_round);
				} else {
					binding.imageview9.setImageResource(R.drawable.icon_notifications_active_round);
				}
			}
			@Override
			public void onCancelled(DatabaseError _databaseError) {
			}
		});
		recoverPaymentsAfterReturning();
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
	public void _dodo() {
	}
	
	private static final String SB_URL =
	"https://xcldgitlntqrczbmqzjp.supabase.co";
	
	private static final String SB_KEY =
	"sb_publishable_UtB_kI7AubYxqMAsa3RPsA_y0XmlzJa";
	
	private org.json.JSONObject getSupabase(
	String url,
	String accessToken) throws Exception {
		
		java.net.HttpURLConnection conn = null;
		
		try {
			java.net.URL requestUrl = new java.net.URL(url);
			conn = (java.net.HttpURLConnection) requestUrl.openConnection();
			conn.setRequestMethod("GET");
			conn.setConnectTimeout(20000);
			conn.setReadTimeout(20000);
			conn.setRequestProperty("apikey", SB_KEY);
			conn.setRequestProperty("Accept", "application/json");
			
			if (accessToken != null && accessToken.length() > 0) {
				conn.setRequestProperty("Authorization", "Bearer " + accessToken);
			}
			
			int responseCode = conn.getResponseCode();
			java.io.InputStream inputStream;
			
			if (responseCode >= 200 && responseCode < 300) {
				inputStream = conn.getInputStream();
			} else {
				inputStream = conn.getErrorStream();
			}
			
			java.io.BufferedReader reader = new java.io.BufferedReader(
			new java.io.InputStreamReader(inputStream, "UTF-8"));
			StringBuilder response = new StringBuilder();
			String line;
			
			while ((line = reader.readLine()) != null) {
				response.append(line);
			}
			reader.close();
			
			if (responseCode < 200 || responseCode >= 300) {
				throw new Exception("HTTP " + responseCode + ": " + response.toString());
			}
			
			return new org.json.JSONObject(response.toString());
			
		} finally {
			if (conn != null) {
				conn.disconnect();
			}
		}
	}
	
	private org.json.JSONObject postSupabase(
	String url,
	org.json.JSONObject body,
	String accessToken
	) throws Exception {
		
		java.net.HttpURLConnection conn = null;
		
		try {
			java.net.URL requestUrl = new java.net.URL(url);
			conn = (java.net.HttpURLConnection) requestUrl.openConnection();
			
			conn.setRequestMethod("POST");
			conn.setConnectTimeout(20000);
			conn.setReadTimeout(20000);
			conn.setDoOutput(true);
			
			conn.setRequestProperty("apikey", SB_KEY);
			conn.setRequestProperty("Content-Type", "application/json");
			
			if (accessToken != null && accessToken.length() > 0) {
				conn.setRequestProperty(
				"Authorization", "Bearer " + accessToken
				);
			}
			
			java.io.OutputStream os = conn.getOutputStream();
			os.write(body.toString().getBytes("UTF-8"));
			os.flush();
			os.close();
			
			int responseCode = conn.getResponseCode();
			
			java.io.InputStream inputStream;
			
			if (responseCode >= 200 && responseCode < 300) {
				inputStream = conn.getInputStream();
			} else {
				inputStream = conn.getErrorStream();
			}
			
			java.io.BufferedReader reader =
			new java.io.BufferedReader(
			new java.io.InputStreamReader(inputStream)
			);
			
			StringBuilder response = new StringBuilder();
			String line;
			
			while ((line = reader.readLine()) != null) {
				response.append(line);
			}
			
			reader.close();
			
			if (responseCode < 200 || responseCode >= 300) {
				throw new Exception(
				"HTTP " + responseCode + ": " + response.toString()
				);
			}
			
			return new org.json.JSONObject(response.toString());
			
		} finally {
			if (conn != null) {
				conn.disconnect();
			}
		}
	}
	
	private org.json.JSONObject getSupabaseOffers(String url, String accessToken) throws Exception {
		java.net.HttpURLConnection conn = null;
		try {
			java.net.URL requestUrl = new java.net.URL(url);
			conn = (java.net.HttpURLConnection) requestUrl.openConnection();
			conn.setRequestMethod("GET");
			conn.setConnectTimeout(20000);
			conn.setReadTimeout(20000);
			conn.setRequestProperty("apikey", SB_KEY);
			conn.setRequestProperty("Accept", "application/json");
			if (accessToken != null && accessToken.length() > 0) {
				conn.setRequestProperty("Authorization", "Bearer " + accessToken);
			}
			
			int responseCode = conn.getResponseCode();
			java.io.InputStream inputStream;
			if (responseCode >= 200 && responseCode < 300) {
				inputStream = conn.getInputStream();
			} else {
				inputStream = conn.getErrorStream();
			}
			if (inputStream == null) {
				throw new Exception("Supabase returned HTTP " + responseCode);
			}
			
			java.io.BufferedReader reader = new java.io.BufferedReader(
			new java.io.InputStreamReader(inputStream, "UTF-8"));
			StringBuilder response = new StringBuilder();
			String line;
			while ((line = reader.readLine()) != null) {
				response.append(line);
			}
			reader.close();
			
			if (responseCode < 200 || responseCode >= 300) {
				throw new Exception("HTTP " + responseCode + ": " + response.toString());
			}
			return new org.json.JSONObject(response.toString());
		} finally {
			if (conn != null) {
				conn.disconnect();
			}
		}
	}
	
	private String formatOfferGhs(int pesewas) {
		return String.format(java.util.Locale.US, "GH₵%.2f", pesewas / 100.0);
	}
	
	private int offerPopupDp(float value) {
		return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
	}
	
	private void styleOfferPopupCard(android.view.View card, boolean selected) {
		android.graphics.drawable.GradientDrawable background =
		new android.graphics.drawable.GradientDrawable();
		background.setColor(selected ? 0xFFF0FAF5 : 0xFFF9FAFC);
		background.setCornerRadius(offerPopupDp(16));
		background.setStroke(offerPopupDp(selected ? 2 : 1),
		selected ? 0xFF07865D : 0xFFE3E8EE);
		card.setBackground(background);
	}
	// Get or refresh the anonymous Supabase session
	private String getSupabaseToken() throws Exception {
		
		android.content.SharedPreferences prefs =
		getSharedPreferences("lobby_payment_session", MODE_PRIVATE);
		
		String token = prefs.getString("access_token", "");
		String refresh = prefs.getString("refresh_token", "");
		
		long expiry = prefs.getLong("expires_at", 0);
		
		if (token.length() > 0 &&
		expiry > System.currentTimeMillis() + 60000) {
			return token;
		}
		
		org.json.JSONObject authBody = new org.json.JSONObject();
		String authUrl;
		
		if (refresh.length() > 0) {
			authUrl = SB_URL +
			"/auth/v1/token?grant_type=refresh_token";
			
			authBody.put("refresh_token", refresh);
			
		} else {
			authUrl = SB_URL + "/auth/v1/signup";
		}
		
		org.json.JSONObject authResult =
		postSupabase(authUrl, authBody, null);
		
		String newToken = authResult.optString("access_token", "");
		String newRefresh = authResult.optString("refresh_token", "");
		
		if (newToken.length() == 0) {
			throw new Exception("Could not create Supabase session.");
		}
		
		long expiresIn = authResult.optLong("expires_in", 3600);
		
		prefs.edit()
		.putString("access_token", newToken)
		.putString("refresh_token", newRefresh)
		.putLong(
		"expires_at",
		System.currentTimeMillis() + (expiresIn * 1000)
		)
		.commit();
		
		return newToken;
	}
	
	private String formatGhs(int pesewas) {
		return String.format(
		java.util.Locale.US,
		"GH₵%.2f",
		pesewas / 100.0
		);
	}
	
	// Show OTP popup when Paystack requests a code
	private void showPaystackOtpDialog(
	final String reference,
	String paystackMessage
	) {
		
		final android.widget.EditText otpInput =
		new android.widget.EditText(this);
		
		otpInput.setSingleLine(true);
		otpInput.setHint("Enter OTP code");
		
		otpInput.setInputType(
		android.text.InputType.TYPE_CLASS_NUMBER
		);
		
		otpInput.setFilters(new android.text.InputFilter[]{
			new android.text.InputFilter.LengthFilter(12)
		});
		
		int padding = (int) (
		16 * getResources().getDisplayMetrics().density
		);
		
		otpInput.setPadding(
		padding, padding, padding, padding
		);
		
		String prompt = paystackMessage;
		
		if (prompt == null || prompt.trim().length() == 0) {
			prompt = "Enter the one-time code sent for this payment.";
		}
		
		prompt += "\n\nEnter the OTP only. Never enter your Mobile Money PIN.";
		
		final android.app.AlertDialog dialog =
		new android.app.AlertDialog.Builder(this)
		.setTitle("Payment OTP Required")
		.setMessage(prompt)
		.setView(otpInput)
		.setPositiveButton("Submit OTP", null)
		.setNegativeButton("Cancel", null)
		.create();
		
		dialog.setOnShowListener(
		new android.content.DialogInterface.OnShowListener() {
			@Override
			public void onShow(
			android.content.DialogInterface interfaceDialog
			) {
				
				android.widget.Button submitButton =
				dialog.getButton(
				android.app.AlertDialog.BUTTON_POSITIVE
				);
				
				submitButton.setOnClickListener(
				new android.view.View.OnClickListener() {
					@Override
					public void onClick(View view) {
						
						String otp = otpInput
						.getText().toString().trim();
						
						if (!otp.matches("[0-9]{4,12}")) {
							otpInput.setError(
							"Enter the 4 to 12 digit OTP."
							);
							return;
						}
						
						dialog.dismiss();
						
						submitPaystackOtp(reference, otp);
					}
				}
				);
			}
		}
		);
		
		dialog.show();
	}
	
	
	// Send OTP securely through Supabase to Paystack
	private void submitPaystackOtp(
	final String reference,
	final String otp
	) {
		
		final android.app.Activity activity = this;
		
		new android.os.AsyncTask<Void, Void, org.json.JSONObject>() {
			
			String errorMessage = "";
			
			protected org.json.JSONObject doInBackground(Void... params) {
				
				try {
					
					String token = getSupabaseToken();
					
					org.json.JSONObject body =
					new org.json.JSONObject();
					
					body.put("reference", reference);
					body.put("otp", otp);
					
					return postSupabase(
					SB_URL +
					"/functions/v1/submit-lobby-payment-otp",
					body,
					token
					);
					
				} catch (Exception e) {
					
					errorMessage = e.getMessage();
					return null;
				}
			}
			
			protected void onPostExecute(
			org.json.JSONObject result
			) {
				
				if (result == null) {
					
					new android.app.AlertDialog.Builder(activity)
					.setTitle("OTP Submission Error")
					.setMessage(errorMessage)
					.setPositiveButton("Try Again",
					new android.content.DialogInterface.OnClickListener() {
						@Override
						public void onClick(
						android.content.DialogInterface d,
						int which
						) {
							showPaystackOtpDialog(
							reference,
							"Please enter your OTP again."
							);
						}
					}
					)
					.setNegativeButton("Close", null)
					.show();
					
					return;
				}
				
				String status = result.optString(
				"status", "pending"
				);
				
				String message = result.optString(
				"display_text", ""
				);
				
				String error = result.optString(
				"error", ""
				);
				
				// Paystack needs the OTP again
				if ("send_otp".equalsIgnoreCase(status)) {
					
					if (error.length() > 0) {
						message = error +
						"\n\nPlease check the code and try again.";
					}
					
					showPaystackOtpDialog(reference, message);
					return;
				}
				
				// Payment failed
				if ("failed".equalsIgnoreCase(status)
				|| "timeout".equalsIgnoreCase(status)) {
					
					new android.app.AlertDialog.Builder(activity)
					.setTitle("Payment Failed")
					.setMessage(
					message.length() > 0
					? message
					: "Paystack could not complete this payment."
					)
					.setPositiveButton("OK", null)
					.show();
					
					return;
				}
				
				// Paystack says successful: verify with our backend
				if ("success".equalsIgnoreCase(status)) {
					
					verifyLobbyPayment(reference);
					return;
				}
				
				// OTP accepted, but payment may still need approval
				// OTP accepted, but payment may still need approval
				String pendingMessage;
				
				if (message.length() > 0) {
					pendingMessage = message +
					"\n\nComplete any remaining approval on your phone, then check payment.";
				} else {
					pendingMessage = "Your code was submitted. Complete any remaining approval on your phone, then check payment.";
				}
				
				android.content.DialogInterface.OnClickListener checkListener =
				new android.content.DialogInterface.OnClickListener() {
					@Override
					public void onClick(
					android.content.DialogInterface d,
					int which
					) {
						verifyLobbyPayment(reference);
					}
				};
				
				android.app.AlertDialog.Builder pendingDialog =
				new android.app.AlertDialog.Builder(activity);
				
				pendingDialog.setTitle("OTP Submitted");
				pendingDialog.setMessage(pendingMessage);
				pendingDialog.setPositiveButton("Check Payment", checkListener);
				pendingDialog.setNegativeButton("Close", null);
				pendingDialog.show();
			}
		}.execute();
	}
	
	
	// Start Paystack Mobile Money payment
	private void startPaymentRequest(
	String offerCode,
	String phone,
	String email,
	String networkCode) 
	{
		startPaymentRequest(offerCode, phone, email, networkCode, "");
	}
	
	private void startPaymentRequest(
	final String offerCode,
	final String phone,
	final String email,
	final String networkCode,
	final String discountCode) {
		
		if (!isPurchaseUnlocked()) {
			showStarterRedemptionRequired();
			return;
		}
		
		final android.app.Activity activity = this;
		
		new android.os.AsyncTask<Void, Void, org.json.JSONObject>() {
			
			String errorMessage = "";
			
			protected org.json.JSONObject doInBackground(Void... params) {
				
				try {
					
					String token = getSupabaseToken();
					
					org.json.JSONObject body =
					new org.json.JSONObject();
					
					body.put("offer_code", offerCode);
					body.put("phone", phone);
					body.put("email", email);
					body.put("network", networkCode);
					body.put("discount_code", discountCode);
					
					
					return postSupabase(
					SB_URL +
					"/functions/v1/create-lobby-payment",
					body,
					token
					);
					
				} catch (Exception e) {
					errorMessage = e.getMessage();
					return null;
				}
			}
			
			protected void onPostExecute(org.json.JSONObject result) {
				
				if (result == null) {
					
					new android.app.AlertDialog.Builder(activity)
					.setTitle("Payment Error")
					.setMessage(errorMessage)
					.setPositiveButton("OK", null)
					.show();
					
					return;
				}
				
				String status = result.optString("status", "pending");
				String message = result.optString(
				"display_text",
				"Check your phone for the Mobile Money payment prompt."
				);
				
				final String reference =
				result.optString("reference", "");
				
				// Handle Paystack OTP request
				if ("send_otp".equalsIgnoreCase(status)) {
					
					if (reference.length() > 0) {
						showPaystackOtpDialog(reference, message);
					} else {
						new android.app.AlertDialog.Builder(activity)
						.setTitle("Payment Error")
						.setMessage("Paystack requested an OTP, but the payment reference is missing.")
						.setPositiveButton("OK", null)
						.show();
					}
					
					return;
				}
				
				if ("failed".equalsIgnoreCase(status)) {
					
					new android.app.AlertDialog.Builder(activity)
					.setTitle("Payment Failed")
					.setMessage(message)
					.setPositiveButton("OK", null)
					.show();
					
					return;
				}
				
				
				if (reference.length() > 0) {
					
					android.widget.Toast.makeText(
					activity,
					"Payment request sent. Checking payment automatically...",
					android.widget.Toast.LENGTH_LONG
					).show();
					
					// Start automatic Paystack verification.
					verifyLobbyPayment(reference);
					
				} else {
					
					new android.app.AlertDialog.Builder(activity)
					.setTitle("Payment Error")
					.setMessage(
					"Payment was initiated, but the transaction reference is missing."
					)
					.setPositiveButton("OK", null)
					.show();
				}
				
			}
			
		}.execute();
	}
	
	
	// Verify payment with Supabase
	
	private void verifyLobbyPayment(final String reference) {
		
		if (reference == null || reference.trim().length() == 0) {
			return;
		}
		
		final android.app.Activity activity = this;
		
		final android.os.Handler handler =
		new android.os.Handler(
		android.os.Looper.getMainLooper()
		);
		
		final int maxAttempts = 60;
		final long checkInterval = 5000;
		
		final int[] attempts = {0};
		
		final android.app.ProgressDialog progress =
		new android.app.ProgressDialog(activity);
		
		progress.setTitle("Verifying Payment");
		progress.setMessage(
		"Waiting for Paystack confirmation. Please keep the app open..."
		);
		progress.setCancelable(false);
		progress.show();
		
		final Runnable[] verificationTask = new Runnable[1];
		
		verificationTask[0] = new Runnable() {
			
			@Override
			public void run() {
				
				if (activity.isFinishing()) {
					if (progress.isShowing()) {
						progress.dismiss();
					}
					return;
				}
				
				attempts[0]++;
				
				new android.os.AsyncTask<Void, Void, org.json.JSONObject>() {
					
					String errorMessage = "";
					
					protected org.json.JSONObject doInBackground(Void... params) {
						
						try {
							
							String token = getSupabaseToken();
							
							org.json.JSONObject body =
							new org.json.JSONObject();
							
							body.put("reference", reference);
							
							return postSupabase(
							SB_URL +
							"/functions/v1/verify-lobby-payment",
							body,
							token
							);
							
						} catch (Exception e) {
							
							errorMessage = e.getMessage();
							return null;
						}
					}
					
					protected void onPostExecute(
					org.json.JSONObject result
					) {
						
						if (activity.isFinishing()) {
							if (progress.isShowing()) {
								progress.dismiss();
							}
							return;
						}
						
						// Retry automatically if the server is temporarily unavailable.
						if (result == null) {
							
							if (attempts[0] < maxAttempts) {
								
								progress.setMessage(
								"Connecting to Paystack... Checking again automatically."
								);
								
								handler.postDelayed(
								verificationTask[0],
								checkInterval
								);
								
							} else {
								
								progress.dismiss();
								
								new android.app.AlertDialog.Builder(activity)
								.setTitle("Verification Delayed")
								.setMessage(
								"We could not confirm your payment yet. " +
								"This does not necessarily mean it failed. " +
								"Please do not pay again while this transaction is being checked."
								)
								.setPositiveButton("OK", null)
								.show();
							}
							
							return;
						}
						
						String status =
						result.optString("status", "pending");
						
						boolean paid =
						result.optBoolean("paid", false);
						
						// PAYMENT SUCCESSFUL
						if ("success".equalsIgnoreCase(status) && paid) {
							
							progress.dismiss();
							
							int amountPesewas =
							result.optInt("amount_pesewas");
							
							double amountGhs =
							amountPesewas / 100.0;
							
							String offerCode =
							result.optString("offer_code");
							
							int bundleMb =
							result.optInt("bundle_mb", 0);
							
							// Prevent the same reference from crediting twice.
							android.content.SharedPreferences verifiedPrefs =
							activity.getSharedPreferences(
							"lobby_verified_payments",
							android.content.Context.MODE_PRIVATE
							);
							
							if (!verifiedPrefs.getBoolean(reference, false)) {
								
								if (amountPesewas > 0 && bundleMb > 0) {
									
									onPaymentSuccessful(
									amountGhs,
									offerCode,
									bundleMb
									);
									
									verifiedPrefs.edit()
									.putBoolean(reference, true)
									.commit();
								}
							}
							
							new android.app.AlertDialog.Builder(activity)
							.setTitle("Payment Successful")
							.setMessage(
							"Your payment has been verified successfully!"
							)
							.setPositiveButton("OK", null)
							.show();
							
						}
						
						// PAYMENT FAILED
						else if ("failed".equalsIgnoreCase(status)) {
							
							progress.dismiss();
							
							new android.app.AlertDialog.Builder(activity)
							.setTitle("Payment Failed")
							.setMessage(
							"Your payment was not successful. Please try again if needed."
							)
							.setPositiveButton("OK", null)
							.show();
						}
						
						// PAYMENT STILL PENDING
						else {
							
							if (attempts[0] < maxAttempts) {
								
								progress.setMessage(
								"Your payment is still pending. " +
								"Approve the Mobile Money prompt if needed. " +
								"Checking automatically (" +
								attempts[0] + "/" + maxAttempts + ")"
								);
								
								handler.postDelayed(
								verificationTask[0],
								checkInterval
								);
								
							} else {
								
								progress.dismiss();
								
								new android.app.AlertDialog.Builder(activity)
								.setTitle("Payment Still Pending")
								.setMessage(
								"Paystack has not confirmed this payment yet. " +
								"Please do not make another payment until the status is resolved."
								)
								.setPositiveButton("OK", null)
								.show();
							}
						}
					}
					
				}.execute();
			}
		};
		
		// Start automatic verification immediately.
		handler.post(verificationTask[0]);
	}
	
	private void onPaymentSuccessful(
	double amountGhs,
	String offerCode,
	int bundleMb) {
		final double a_amount = amountGhs;
		String message = String.format(
		java.util.Locale.US,
		"Payment successful! Amount paid: GH₵%.2f",
		amountGhs);
		
		android.widget.Toast.makeText(
		MainActivity.this,
		message,
		android.widget.Toast.LENGTH_LONG).show();
		
		if (bundleMb <= 0) {
			android.widget.Toast.makeText(
			MainActivity.this,
			"Payment was verified, but the bundle amount was not returned. Please contact support.",
			android.widget.Toast.LENGTH_LONG).show();
			return;
		}
		
		internet_bundle = internet_bundle + bundleMb;
		binding.dataRemaining.setText(
		"Bundle Remaining \n " + String.valueOf((long) internet_bundle) + " MB");
		sp.edit().putString("available", String.valueOf((long) internet_bundle)).commit();
		if (starterBalanceGranted && id.length() > 0) {
			users.child(id).child("availableBalanceMb").setValue((long) Math.max(0, Math.round(internet_bundle)));
		}
		
		if ("ghs_1".equals(offerCode)) {
			sp.edit().putString("not_first_time", "yes").commit();
			binding.first.setVisibility(View.GONE);
			binding.first.setEnabled(false);
		}
		
		showFireCloudNotification("Fire Cloud", "Your payment was received. \n You can now redeem your credited balance",1);
		
		
		try{
			final double finalAmountGhs = amountGhs;
			
			ads.child(my_admin).child("balance").runTransaction(new com.google.firebase.database.Transaction.Handler() {
				@Override
				public com.google.firebase.database.Transaction.Result doTransaction(
				com.google.firebase.database.MutableData mutableData) {
					
					Object currentVal = mutableData.getValue();
					double currentBalance = 0.0;
					
					if (currentVal != null) {
						try {
							currentBalance = Double.parseDouble(currentVal.toString());
						} catch (NumberFormatException e) {
							// Abort if the database value isn't a valid number
							return com.google.firebase.database.Transaction.abort();
						}
					}
					
					// Keep storing as String to match your existing database schema
					double updatedBalance = currentBalance + finalAmountGhs;
					mutableData.setValue(String.format(java.util.Locale.US, "%.2f", updatedBalance));
					
					return com.google.firebase.database.Transaction.success(mutableData);
				}
				
				@Override
				public void onComplete(
				com.google.firebase.database.DatabaseError databaseError,
				boolean committed,
				com.google.firebase.database.DataSnapshot dataSnapshot) {
					if (databaseError != null) {
						android.util.Log.e("FirebaseTransaction", "Balance update failed: " + databaseError.getMessage());
					}
				}
			});
		}catch(Exception e){
			
		}
		
		
		com.google.android.material.snackbar.Snackbar.make(
		binding.textview1,
		"Bundle credited successfully",
		com.google.android.material.snackbar.Snackbar.LENGTH_LONG).show();
	}
	private void _showOffersPopup() {
		if (!isPurchaseUnlocked()) {
			showStarterRedemptionRequired();
			return;
		}
		final android.app.Dialog dialog = new android.app.Dialog(this);
		dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
		dialog.setCancelable(true);
		
		final int dark = 0xFF1B2738;
		final int green = 0xFF087F5B;
		final int grey = 0xFF697482;
		final int densityPad = offerPopupDp(18);
		
		android.widget.ScrollView scroll = new android.widget.ScrollView(this);
		scroll.setFillViewport(true);
		scroll.setClipToPadding(false);
		
		final android.widget.LinearLayout panel = new android.widget.LinearLayout(this);
		panel.setOrientation(android.widget.LinearLayout.VERTICAL);
		panel.setPadding(densityPad, offerPopupDp(14), densityPad, offerPopupDp(20));
		
		android.graphics.drawable.GradientDrawable panelBackground =
		new android.graphics.drawable.GradientDrawable();
		panelBackground.setColor(0xFFFFFFFF);
		panelBackground.setCornerRadius(offerPopupDp(22));
		panel.setBackground(panelBackground);
		
		final com.airbnb.lottie.LottieAnimationView animation =
		new com.airbnb.lottie.LottieAnimationView(this);
		animation.setAnimation("New button.json");
		animation.setRepeatCount(-1);
		animation.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
		android.widget.LinearLayout.LayoutParams animationParams =
		new android.widget.LinearLayout.LayoutParams(-1, offerPopupDp(92));
		panel.addView(animation, animationParams);
		
		android.widget.TextView title = new android.widget.TextView(this);
		title.setText("SPECIAL MTN DATA OFFERS");
		title.setTextSize(21);
		title.setTextColor(dark);
		title.setTypeface(null, android.graphics.Typeface.BOLD);
		title.setGravity(android.view.Gravity.CENTER);
		panel.addView(title);
		
		android.widget.TextView subtitle = new android.widget.TextView(this);
		subtitle.setText("Choose a bundle. Live offers are loaded for you.");
		subtitle.setTextSize(12);
		subtitle.setTextColor(grey);
		subtitle.setGravity(android.view.Gravity.CENTER);
		android.widget.LinearLayout.LayoutParams subtitleParams =
		new android.widget.LinearLayout.LayoutParams(-1, -2);
		subtitleParams.bottomMargin = offerPopupDp(12);
		panel.addView(subtitle, subtitleParams);
		
		android.widget.TextView chooseLabel = new android.widget.TextView(this);
		chooseLabel.setText("AVAILABLE BUNDLES");
		chooseLabel.setTextSize(11);
		chooseLabel.setTextColor(grey);
		chooseLabel.setTypeface(null, android.graphics.Typeface.BOLD);
		panel.addView(chooseLabel);
		
		final android.widget.TextView loadStatus = new android.widget.TextView(this);
		loadStatus.setText("Loading current offers...");
		loadStatus.setTextSize(12);
		loadStatus.setTextColor(grey);
		loadStatus.setPadding(0, offerPopupDp(10), 0, offerPopupDp(10));
		panel.addView(loadStatus);
		
		final android.widget.LinearLayout offersContainer = new android.widget.LinearLayout(this);
		offersContainer.setOrientation(android.widget.LinearLayout.VERTICAL);
		panel.addView(offersContainer);
		
		android.widget.TextView networkLabel = new android.widget.TextView(this);
		networkLabel.setText("MOBILE MONEY NETWORK");
		networkLabel.setTextSize(11);
		networkLabel.setTextColor(grey);
		networkLabel.setTypeface(null, android.graphics.Typeface.BOLD);
		android.widget.LinearLayout.LayoutParams networkLabelParams =
		new android.widget.LinearLayout.LayoutParams(-1, -2);
		networkLabelParams.topMargin = offerPopupDp(12);
		panel.addView(networkLabel, networkLabelParams);
		
		final android.widget.Spinner networkSpinner = new android.widget.Spinner(this);
		String[] networks = new String[] {
			"MTN MoMo",
			"ATMoney / AirtelTigo",
			"Telecel Cash"
		};
		android.widget.ArrayAdapter<String> networkAdapter =
		new android.widget.ArrayAdapter<String>(
		this, android.R.layout.simple_spinner_item, networks) {
			
			@Override
			public android.view.View getView(int position, android.view.View convertView, android.view.ViewGroup parent) {
				android.view.View view = super.getView(position, convertView, parent);
				((android.widget.TextView) view).setTextColor(dark); // Selected item color
				return view;
			}
			
			@Override
			public android.view.View getDropDownView(int position, android.view.View convertView, android.view.ViewGroup parent) {
				android.view.View view = super.getDropDownView(position, convertView, parent);
				((android.widget.TextView) view).setTextColor(dark); // Dropdown list items color
				return view;
			}
		};
		
		networkAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		networkSpinner.setAdapter(networkAdapter);
		panel.addView(networkSpinner);
		
		final android.widget.EditText phoneInput = new android.widget.EditText(this);
		phoneInput.setHint("Mobile Money number");
		phoneInput.setSingleLine(true);
		phoneInput.setTextSize(14);
		phoneInput.setTextColor(dark);
		phoneInput.setHintTextColor(dark);
		phoneInput.setInputType(android.text.InputType.TYPE_CLASS_PHONE);
		panel.addView(phoneInput);
		
		final android.widget.EditText emailInput = new android.widget.EditText(this);
		emailInput.setHint("Email address");
		emailInput.setSingleLine(true);
		emailInput.setTextColor(dark);
		emailInput.setHintTextColor(dark);
		emailInput.setTextSize(14);
		emailInput.setInputType(android.text.InputType.TYPE_CLASS_TEXT
		| android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
		panel.addView(emailInput);
		
		final android.widget.EditText discountInput = new android.widget.EditText(this);
		discountInput.setHint("Discount code (optional)");
		discountInput.setSingleLine(true);
		discountInput.setTextColor(dark);
		discountInput.setHintTextColor(dark);
		discountInput.setTextSize(14);
		discountInput.setInputType(android.text.InputType.TYPE_CLASS_TEXT
		| android.text.InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);
		panel.addView(discountInput);
		
		final android.widget.Button applyButton = new android.widget.Button(this);
		applyButton.setText("APPLY DISCOUNT CODE");
		applyButton.setTextColor(green);
		panel.addView(applyButton);
		
		android.widget.LinearLayout priceBox = new android.widget.LinearLayout(this);
		priceBox.setOrientation(android.widget.LinearLayout.VERTICAL);
		priceBox.setPadding(offerPopupDp(14), offerPopupDp(10),
		offerPopupDp(14), offerPopupDp(10));
		android.graphics.drawable.GradientDrawable priceBackground =
		new android.graphics.drawable.GradientDrawable();
		priceBackground.setColor(0xFFF2F8F4);
		priceBackground.setCornerRadius(offerPopupDp(14));
		priceBackground.setStroke(offerPopupDp(1), 0xFFDDEBE2);
		priceBox.setBackground(priceBackground);
		android.widget.LinearLayout.LayoutParams priceBoxParams =
		new android.widget.LinearLayout.LayoutParams(-1, -2);
		priceBoxParams.topMargin = offerPopupDp(8);
		priceBoxParams.bottomMargin = offerPopupDp(8);
		panel.addView(priceBox, priceBoxParams);
		
		final android.widget.TextView originalPriceText = new android.widget.TextView(this);
		originalPriceText.setText("Bundle price: --");
		originalPriceText.setTextColor(dark);
		originalPriceText.setTextSize(13);
		priceBox.addView(originalPriceText);
		
		final android.widget.TextView discountText = new android.widget.TextView(this);
		discountText.setText("Discount: GH₵0.00");
		discountText.setTextColor(green);
		discountText.setTextSize(13);
		priceBox.addView(discountText);
		
		final android.widget.TextView totalText = new android.widget.TextView(this);
		totalText.setText("TOTAL: --");
		totalText.setTextColor(dark);
		totalText.setTextSize(18);
		totalText.setTypeface(null, android.graphics.Typeface.BOLD);
		android.widget.LinearLayout.LayoutParams totalParams =
		new android.widget.LinearLayout.LayoutParams(-1, -2);
		totalParams.topMargin = offerPopupDp(4);
		priceBox.addView(totalText, totalParams);
		
		final android.widget.TextView statusText = new android.widget.TextView(this);
		statusText.setText("Select a bundle to continue.");
		statusText.setTextSize(12);
		statusText.setTextColor(grey);
		statusText.setGravity(android.view.Gravity.CENTER);
		android.widget.LinearLayout.LayoutParams statusParams =
		new android.widget.LinearLayout.LayoutParams(-1, -2);
		statusParams.topMargin = offerPopupDp(5);
		statusParams.bottomMargin = offerPopupDp(5);
		panel.addView(statusText, statusParams);
		
		final android.widget.Button payButton = new android.widget.Button(this);
		payButton.setText("CONTINUE TO PAYMENT");
		payButton.setTextColor(0xFFFFFFFF);
		payButton.setAllCaps(false);
		payButton.setTextSize(15);
		android.graphics.drawable.GradientDrawable payBackground =
		new android.graphics.drawable.GradientDrawable();
		payBackground.setColor(green);
		payBackground.setCornerRadius(offerPopupDp(14));
		payButton.setBackground(payBackground);
		payButton.setEnabled(false);
		panel.addView(payButton);
		
		android.widget.Button cancelButton = new android.widget.Button(this);
		cancelButton.setText("CLOSE");
		cancelButton.setAllCaps(false);
		panel.addView(cancelButton);
		
		scroll.addView(panel);
		dialog.setContentView(scroll);
		
		final org.json.JSONObject[] selectedOffer = new org.json.JSONObject[] { null };
		final String[] appliedDiscountCode = new String[] { "" };
		final int[] currentListPrice = new int[] { 0 };
		final int[] currentDiscount = new int[] { 0 };
		final boolean[] offersLoaded = new boolean[] { false };
		final java.util.ArrayList<android.view.View> offerCards =
		new java.util.ArrayList<android.view.View>();
		
		dialog.setOnDismissListener(new android.content.DialogInterface.OnDismissListener() {
			@Override
			public void onDismiss(android.content.DialogInterface dismissedDialog) {
				animation.cancelAnimation();
			}
		});
		
		cancelButton.setOnClickListener(new android.view.View.OnClickListener() {
			@Override
			public void onClick(android.view.View view) {
				dialog.dismiss();
			}
		});
		
		applyButton.setOnClickListener(new android.view.View.OnClickListener() {
			@Override
			public void onClick(android.view.View view) {
				if (!offersLoaded[0] || selectedOffer[0] == null) {
					statusText.setText("Please wait for offers to load.");
					return;
				}
				
				final String code = discountInput.getText().toString().trim()
				.toUpperCase(java.util.Locale.US);
				if (code.length() == 0) {
					appliedDiscountCode[0] = "";
					currentDiscount[0] = 0;
					discountText.setText("Discount: GH₵0.00");
					totalText.setText("TOTAL: " + formatOfferGhs(currentListPrice[0]));
					statusText.setText("No discount code applied.");
					return;
				}
				
				applyButton.setEnabled(false);
				appliedDiscountCode[0] = "";
				currentDiscount[0] = 0;
				discountText.setText("Discount: GH₵0.00");
				totalText.setText("TOTAL: " + formatOfferGhs(currentListPrice[0]));
				statusText.setText("Checking discount code...");
				
				new android.os.AsyncTask<Void, Void, org.json.JSONObject>() {
					String errorMessage = "";
					
					@Override
					protected org.json.JSONObject doInBackground(Void... params) {
						try {
							String token = getSupabaseToken();
							org.json.JSONObject body = new org.json.JSONObject();
							body.put("offer_code", selectedOffer[0].optString("offer_code", ""));
							body.put("discount_code", code);
							return postSupabase(
							SB_URL + "/functions/v1/get-lobby-offers",
							body,
							token);
						} catch (Exception e) {
							errorMessage = e.getMessage();
							return null;
						}
					}
					
					@Override
					protected void onPostExecute(org.json.JSONObject result) {
						applyButton.setEnabled(true);
						if (!dialog.isShowing()) {
							return;
						}
						if (result == null) {
							statusText.setText("Could not check code: " + errorMessage);
							return;
						}
						
						org.json.JSONObject quote = result.optJSONObject("quote");
						if (!result.optBoolean("valid") || quote == null) {
							statusText.setText(result.optString(
							"error", "This discount code is not valid."));
							discountText.setText("Discount: GH₵0.00");
							totalText.setText("TOTAL: " + formatOfferGhs(currentListPrice[0]));
							return;
						}
						
						String quoteOfferCode = quote.optString("offer_code", "");
						String selectedCode = selectedOffer[0].optString("offer_code", "");
						if (!selectedCode.equals(quoteOfferCode)) {
							statusText.setText("The selected bundle changed. Apply the code again.");
							return;
						}
						
						int listPrice = quote.optInt("list_price_pesewas", currentListPrice[0]);
						int discount = quote.optInt("discount_pesewas", 0);
						int finalPrice = quote.optInt("amount_pesewas", listPrice);
						currentListPrice[0] = listPrice;
						currentDiscount[0] = discount;
						appliedDiscountCode[0] = code;
						
						originalPriceText.setText("Bundle price: " + formatOfferGhs(listPrice));
						discountText.setText("Discount: -" + formatOfferGhs(discount));
						totalText.setText("TOTAL: " + formatOfferGhs(finalPrice));
						statusText.setText("Discount applied successfully.");
					}
				}.execute();
			}
		});
		
		payButton.setOnClickListener(new android.view.View.OnClickListener() {
			@Override
			public void onClick(android.view.View view) {
				if (!isPurchaseUnlocked()) {
					dialog.dismiss();
					showStarterRedemptionRequired();
					return;
				}
				if (!offersLoaded[0] || selectedOffer[0] == null) {
					statusText.setText("Please select an available offer.");
					return;
				}
				
				String typedCode = discountInput.getText().toString().trim()
				.toUpperCase(java.util.Locale.US);
				if (!typedCode.equals(appliedDiscountCode[0])) {
					statusText.setText("Tap APPLY DISCOUNT CODE before continuing.");
					return;
				}
				
				final String phone = phoneInput.getText().toString().trim();
				final String email = emailInput.getText().toString().trim();
				if (!phone.matches("^(0[0-9]{9}|\\+233[0-9]{9}|233[0-9]{9})$")) {
					phoneInput.setError("Enter a valid Ghana phone number");
					return;
				}
				if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
					emailInput.setError("Enter a valid email address");
					return;
				}
				
				String networkCode = "mtn";
				int networkPosition = networkSpinner.getSelectedItemPosition();
				if (networkPosition == 1) {
					networkCode = "atl";
				} else if (networkPosition == 2) {
					networkCode = "vod";
				}
				
				String offerCode = selectedOffer[0].optString("offer_code", "");
				String discountCode = appliedDiscountCode[0];
				payButton.setEnabled(false);
				payButton.setText("PLEASE WAIT...");
				statusText.setText("Starting your payment...");
				dialog.dismiss();
				
				startPaymentRequest(offerCode, phone, email, networkCode, discountCode);
			}
		});
		
		dialog.show();
		if (dialog.getWindow() != null) {
			dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
			dialog.getWindow().setLayout(
			(int) (getResources().getDisplayMetrics().widthPixels * 0.92),
			(int) (getResources().getDisplayMetrics().heightPixels * 0.88));
			dialog.getWindow().setSoftInputMode(
			android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
		}
		animation.playAnimation();
		
		new android.os.AsyncTask<Void, Void, org.json.JSONObject>() {
			String errorMessage = "";
			
			@Override
			protected org.json.JSONObject doInBackground(Void... params) {
				try {
					String token = getSupabaseToken();
					return getSupabaseOffers(
					SB_URL + "/functions/v1/get-lobby-offers",
					token);
				} catch (Exception e) {
					errorMessage = e.getMessage();
					return null;
				}
			}
			
			@Override
			protected void onPostExecute(org.json.JSONObject result) {
				if (!dialog.isShowing()) {
					return;
				}
				if (result == null) {
					loadStatus.setText("Could not load offers: " + errorMessage);
					return;
				}
				
				org.json.JSONArray array = result.optJSONArray("offers");
				if (array == null || array.length() == 0) {
					loadStatus.setText("No offers are currently available.");
					return;
				}
				
				int i;
				for (i = 0; i < array.length(); i++) {
					final org.json.JSONObject offer = array.optJSONObject(i);
					if (offer == null) {
						continue;
					}
					
					final String offerCode = offer.optString("offer_code", "");
					if (offerCode.length() == 0) {
						continue;
					}
					
					// Keep the GH₵1 first-time offer out of the normal menu after it has been redeemed.
					if ("ghs_1".equals(offerCode) && sp.contains("not_first_time")) {
						continue;
					}
					
					final android.widget.LinearLayout card =
					new android.widget.LinearLayout(MainActivity.this);
					card.setOrientation(android.widget.LinearLayout.HORIZONTAL);
					card.setGravity(android.view.Gravity.CENTER_VERTICAL);
					card.setPadding(offerPopupDp(13), offerPopupDp(12),
					offerPopupDp(13), offerPopupDp(12));
					styleOfferPopupCard(card, false);
					
					android.widget.LinearLayout cardText =
					new android.widget.LinearLayout(MainActivity.this);
					cardText.setOrientation(android.widget.LinearLayout.VERTICAL);
					
					android.widget.TextView offerTitle =
					new android.widget.TextView(MainActivity.this);
					offerTitle.setText(offer.optString("title", "Data bundle"));
					offerTitle.setTextSize(15);
					offerTitle.setTextColor(dark);
					offerTitle.setTypeface(null, android.graphics.Typeface.BOLD);
					cardText.addView(offerTitle);
					
					android.widget.TextView dataLabel =
					new android.widget.TextView(MainActivity.this);
					dataLabel.setText(offer.optString("data_label", ""));
					dataLabel.setTextSize(13);
					dataLabel.setTextColor(grey);
					android.widget.LinearLayout.LayoutParams dataParams =
					new android.widget.LinearLayout.LayoutParams(-2, -2);
					dataParams.topMargin = offerPopupDp(3);
					cardText.addView(dataLabel, dataParams);
					
					android.widget.LinearLayout.LayoutParams cardTextParams =
					new android.widget.LinearLayout.LayoutParams(0, -2, 1.0f);
					card.addView(cardText, cardTextParams);
					
					android.widget.LinearLayout priceColumn =
					new android.widget.LinearLayout(MainActivity.this);
					priceColumn.setOrientation(android.widget.LinearLayout.VERTICAL);
					priceColumn.setGravity(android.view.Gravity.RIGHT);
					
					String promoLabel = offer.optString("promo_label", "").trim();
					if (promoLabel.length() > 0) {
						android.widget.TextView badge =
						new android.widget.TextView(MainActivity.this);
						badge.setText("✦ " + promoLabel);
						badge.setTextSize(10);
						badge.setTextColor(0xFF704600);
						badge.setTypeface(null, android.graphics.Typeface.BOLD);
						badge.setSingleLine(true);
						badge.setPadding(offerPopupDp(8), offerPopupDp(4),
						offerPopupDp(8), offerPopupDp(4));
						android.graphics.drawable.GradientDrawable badgeBackground =
						new android.graphics.drawable.GradientDrawable();
						badgeBackground.setColor(0xFFFFF1C7);
						badgeBackground.setCornerRadius(offerPopupDp(20));
						badge.setBackground(badgeBackground);
						priceColumn.addView(badge);
						badge.setScaleX(0.88f);
						badge.setScaleY(0.88f);
						badge.animate().scaleX(1.0f).scaleY(1.0f)
						.setDuration(320).setStartDelay(i * 45L).start();
					}
					
					android.widget.TextView priceText =
					new android.widget.TextView(MainActivity.this);
					priceText.setText(formatOfferGhs(offer.optInt("price_pesewas", 0)));
					priceText.setTextSize(16);
					priceText.setTextColor(green);
					priceText.setTypeface(null, android.graphics.Typeface.BOLD);
					android.widget.LinearLayout.LayoutParams priceTextParams =
					new android.widget.LinearLayout.LayoutParams(-2, -2);
					priceTextParams.topMargin = offerPopupDp(4);
					priceColumn.addView(priceText, priceTextParams);
					card.addView(priceColumn);
					
					android.widget.LinearLayout.LayoutParams cardParams =
					new android.widget.LinearLayout.LayoutParams(-1, -2);
					cardParams.bottomMargin = offerPopupDp(8);
					offersContainer.addView(card, cardParams);
					offerCards.add(card);
					
					card.setAlpha(0.0f);
					card.setTranslationY(offerPopupDp(12));
					card.animate().alpha(1.0f).translationY(0.0f)
					.setDuration(260).setStartDelay(Math.min(i * 55L, 330L)).start();
					
					card.setOnClickListener(new android.view.View.OnClickListener() {
						@Override
						public void onClick(android.view.View view) {
							selectedOffer[0] = offer;
							currentListPrice[0] = offer.optInt("price_pesewas", 0);
							currentDiscount[0] = 0;
							appliedDiscountCode[0] = "";
							discountInput.setText("");
							
							originalPriceText.setText(
							"Bundle price: " + formatOfferGhs(currentListPrice[0]));
							discountText.setText("Discount: GH₵0.00");
							totalText.setText("TOTAL: " + formatOfferGhs(currentListPrice[0]));
							
							int j;
							for (j = 0; j < offerCards.size(); j++) {
								styleOfferPopupCard(offerCards.get(j), offerCards.get(j) == card);
							}
							
							String selectedLabel = offer.optString("promo_label", "").trim();
							if (selectedLabel.length() > 0) {
								statusText.setText(selectedLabel + " selected. You can continue when ready.");
							} else {
								statusText.setText("Bundle selected. You can continue when ready.");
							}
							payButton.setEnabled(true);
						}
					});
				}
				
				if (offerCards.size() == 0) {
					loadStatus.setText("No offers are currently available for this account.");
					return;
				}
				
				offersLoaded[0] = true;
				loadStatus.setText("Tap an offer card to select it.");
				offerCards.get(0).performClick();
			}
		}.execute();
	}
	
	private void recoverPaymentsAfterReturning() {
		
		final android.app.Activity activity = this;
		
		new android.os.AsyncTask<Void, Void, org.json.JSONObject>() {
			
			String errorMessage = "";
			
			@Override
			protected org.json.JSONObject doInBackground(Void... params) {
				try {
					String token = getSupabaseToken();
					
					return postSupabase(
					SB_URL + "/functions/v1/recover-lobby-payments",
					new org.json.JSONObject(),
					token
					);
					
				} catch (Exception e) {
					errorMessage = e.getMessage();
					return null;
				}
			}
			
			@Override
			protected void onPostExecute(org.json.JSONObject result) {
				
				if (result == null) {
					android.util.Log.e(
					"PaymentRecovery",
					"Recovery failed: " + errorMessage
					);
					return;
				}
				
				org.json.JSONArray payments =
				result.optJSONArray("payments");
				
				if (payments == null) return;
				
				android.content.SharedPreferences prefs =
				activity.getSharedPreferences(
				"lobby_verified_payments",
				android.content.Context.MODE_PRIVATE
				);
				
				for (int i = 0; i < payments.length(); i++) {
					
					org.json.JSONObject payment =
					payments.optJSONObject(i);
					
					if (payment == null) continue;
					
					String reference =
					payment.optString("reference", "");
					
					boolean paid =
					payment.optBoolean("paid", false);
					
					if (!paid || reference.length() == 0) continue;
					
					if (prefs.getBoolean(reference, false)) continue;
					
					int amountPesewas =
					payment.optInt("amount_pesewas", 0);
					
					String offerCode =
					payment.optString("offer_code", "");
					
					int bundleMb =
					payment.optInt("bundle_mb", 0);
					
					if (amountPesewas > 0 && bundleMb > 0) {
						
						onPaymentSuccessful(
						amountPesewas / 100.0,
						offerCode,
						bundleMb
						);
						
						prefs.edit()
						.putBoolean(reference, true)
						.apply();
					}
				}
			}
			
		}.execute();
		
		
	}
	
	
	public void _lojo() {
	}
	private GradientDrawable makePurpleShape(
	int color1,
	int color2,
	int borderColor
	) {
		GradientDrawable drawable = new GradientDrawable(
		GradientDrawable.Orientation.TL_BR,
		new int[] { color1, color2 }
		);
		
		drawable.setCornerRadius(lobbyDp(20));
		drawable.setStroke(lobbyDp(2), borderColor);
		
		return drawable;
	}
	
	
	private int lobbyDp(float value) {
		return (int) (value *
		getResources().getDisplayMetrics().density + 0.5f);
	}
	
	
	private void stylePurpleViews(View view) {
		
		if (view instanceof TextView) {
			
			TextView textView = (TextView) view;
			
			String text = textView.getText()
			.toString()
			.toLowerCase();
			
			// Best Offers button
			if (text.contains("best offers") || text.contains("refresh") ) {
				
				textView.setBackground(
				makePurpleShape(
				0xFFFFD84D,
				0xFFFFB800,
				0xFFFFE47A
				)
				);
				
				textView.setTextColor(0xFF171126);
				textView.setPadding(
				lobbyDp(18),
				lobbyDp(10),
				lobbyDp(18),
				lobbyDp(10)
				);
				
			}
			
			// Leverage redemption buttons
			else if (text.contains("redeem")) {
				
				textView.setBackground(
				makePurpleShape(0xFF34206E, 0xFF17122F, 0xFF9B68FF)
				
				);
				
				textView.setTextColor(Color.WHITE);
				textView.setPadding(
				lobbyDp(12),
				lobbyDp(9),
				lobbyDp(12),
				lobbyDp(9)
				);
				
			}
			
			
			
			// Data sizes
			else if (text.contains("gb")) {
				
				textView.setTextColor(Color.WHITE);
				
			}
			
			
		}
		
		// Apply the styling to all child views
		if (view instanceof ViewGroup) {
			
			ViewGroup group = (ViewGroup) view;
			
			for (int i = 0; i < group.getChildCount(); i++) {
				stylePurpleViews(group.getChildAt(i));
			}
		}
	}
	private void showCustomerInfoPopup() {
		
		final Dialog infoDialog = new Dialog(MainActivity.this);
		infoDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
		
		// Main popup container
		LinearLayout root = new LinearLayout(this);
		root.setOrientation(LinearLayout.VERTICAL);
		root.setPadding(infoPopupDp(13), infoPopupDp(13),
		infoPopupDp(13), infoPopupDp(13));
		
		GradientDrawable rootBackground = new GradientDrawable(
		GradientDrawable.Orientation.TL_BR,
		new int[] {0xFF130D25, 0xFF251044, 0xFF100B20}
		);
		rootBackground.setCornerRadius(infoPopupDp(25));
		rootBackground.setStroke(infoPopupDp(1), 0xFF7650B8);
		root.setBackground(rootBackground);
		
		// HEADER
		LinearLayout header = new LinearLayout(this);
		header.setOrientation(LinearLayout.HORIZONTAL);
		header.setGravity(Gravity.CENTER_VERTICAL);
		header.setPadding(infoPopupDp(14), infoPopupDp(15),
		infoPopupDp(12), infoPopupDp(15));
		
		GradientDrawable headerBackground = new GradientDrawable(
		GradientDrawable.Orientation.LEFT_RIGHT,
		new int[] {0xFF783DD0, 0xFF35136A}
		);
		headerBackground.setCornerRadius(infoPopupDp(17));
		header.setBackground(headerBackground);
		
		LinearLayout headingTexts = new LinearLayout(this);
		headingTexts.setOrientation(LinearLayout.VERTICAL);
		
		TextView heading = infoPopupText(
		"FIRE CLOUD",
		20,
		Color.WHITE,
		true
		);
		
		TextView subheading = infoPopupText(
		"IMPORTANT CUSTOMER INFORMATION",
		10,
		0xFFE0D1FF,
		true
		);
		
		headingTexts.addView(heading);
		headingTexts.addView(subheading);
		
		LinearLayout.LayoutParams headingParams =
		new LinearLayout.LayoutParams(0,
		ViewGroup.LayoutParams.WRAP_CONTENT, 1);
		
		header.addView(headingTexts, headingParams);
		
		TextView closeIcon = infoPopupText(
		"×",
		29,
		Color.WHITE,
		true
		);
		closeIcon.setGravity(Gravity.CENTER);
		closeIcon.setBackground(infoPopupShape(
		new int[] {0xFF54299B, 0xFF36186B}, 0xFF9A71E2
		));
		
		LinearLayout.LayoutParams closeParams =
		new LinearLayout.LayoutParams(
		infoPopupDp(42), infoPopupDp(42)
		);
		
		header.addView(closeIcon, closeParams);
		
		closeIcon.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				infoDialog.dismiss();
			}
		});
		
		root.addView(header);
		
		// SCROLLABLE INFORMATION
		ScrollView scrollView = new ScrollView(this);
		scrollView.setVerticalScrollBarEnabled(false);
		scrollView.setFillViewport(false);
		
		LinearLayout.LayoutParams scrollParams =
		new LinearLayout.LayoutParams(
		ViewGroup.LayoutParams.MATCH_PARENT, 0, 1
		);
		scrollParams.topMargin = infoPopupDp(13);
		scrollParams.bottomMargin = infoPopupDp(12);
		
		LinearLayout information = new LinearLayout(this);
		information.setOrientation(LinearLayout.VERTICAL);
		
		infoPopupAddCard(information,
		"⛔ Please Note:::",
		"These offers are for MTN Ghana users only. \n\nPlease do not purchase if MTN Ghana is not the provider to redeem"
		);
		
		infoPopupAddCard(information,
		"⚠️ PERMISSIONS",
		"Please take note and agree on these device permissions"
		+ "\n\n1) Make phone calls (For dialing ussd codes)"
		+"\n\n2) Control device actions (This is only to reply to ussd codes, you may report any other findings when spottd)"
		);
		
		infoPopupAddCard(information,
		"01  PAYMENT SECURITY",
		"All payments are well secured through our Paystack integration.\n\nWe recommend using your real email address so you can receive your payment receipts."
		);
		
		infoPopupAddCard(information,
		"02  LEVERAGE BALANCE",
		"Your leverage balance is the minimum balance you need to have in your MoMo wallet before making a redemption.\n\nFor every approved redemption, GH₵0.03 is deducted from your leverage balance as the redemption fee."
		);
		
		infoPopupAddCard(information,
		"03  REDEMPTION REQUIREMENTS",
		"800 MB redemption: Minimum leverage balance of GH₵11.\n\n400 MB redemption: Minimum leverage balance of GH₵4.\n\nYou must meet the required minimum balance for your selected redemption. Otherwise, an insufficient balance error may occur.\n\nOnly GH₵0.03 is deducted from your leverage balance after approval."
		);
		
		infoPopupAddCard(information,
		"04  SUCCESSFUL PAYMENT, BUT NO DATA?",
		"If your payment is successful but your bundle balance is not credited immediately, please contact our support team for assistance."
		);
		
		infoPopupAddCard(information,
		"05  IMPORTANT: APPROVE YOUR PAYMENTS",
		"Please approve all payment requests to Lobby Bundles Paystack before closing the platform.\n\nTo complete incomplete transactions, dial:\n\n*170#  →  6  →  3  →  1,Enter pin, approve"
		);
		
		infoPopupAddCard(information,
		"06  CANCELLED MOMO PROMPT?",
		"If a MoMo payment prompt is accidentally cancelled, dial:\n\n*170#  →  6  →  3  →  1\n\nEnter your pin, then find the approval option for MTN Bundles."
		);
		
		infoPopupAddCard(information,
		"07  DISCOUNTS AND BETTER OFFERS",
		"Discounts may be applied to selected offers from time to time.\n\nAlways check the Better Offers section for updated prices before purchasing."
		);
		
		infoPopupAddCard(information,
		"08  CONTACT SUPPORT",
		"Need assistance? Feel free to contact us at:\n\nlobby.exness@gmail.com"
		);
		
		scrollView.addView(information);
		root.addView(scrollView, scrollParams);
		
		// FOOTER BUTTONS
		LinearLayout footer = new LinearLayout(this);
		footer.setOrientation(LinearLayout.HORIZONTAL);
		footer.setGravity(Gravity.CENTER);
		
		TextView supportButton = infoPopupText(
		"EMAIL SUPPORT",
		12,
		Color.WHITE,
		true
		);
		supportButton.setGravity(Gravity.CENTER);
		supportButton.setBackground(infoPopupShape(
		new int[] {0xFF572C9C, 0xFF351563}, 0xFF9C70E8
		));
		
		TextView doneButton = infoPopupText(
		"I UNDERSTAND",
		12,
		0xFF211237,
		true
		);
		doneButton.setGravity(Gravity.CENTER);
		doneButton.setBackground(infoPopupShape(
		new int[] {0xFFFFDF64, 0xFFFFB900}, 0xFFFFE88B
		));
		
		LinearLayout.LayoutParams actionParams =
		new LinearLayout.LayoutParams(0, infoPopupDp(49), 1);
		
		LinearLayout.LayoutParams secondActionParams =
		new LinearLayout.LayoutParams(0, infoPopupDp(49), 1);
		secondActionParams.leftMargin = infoPopupDp(9);
		
		footer.addView(supportButton, actionParams);
		footer.addView(doneButton, secondActionParams);
		
		supportButton.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				
				try {
					Intent emailIntent = new Intent(
					Intent.ACTION_SENDTO,
					Uri.parse("mailto:lobby.exness@gmail.com")
					);
					
					emailIntent.putExtra(
					Intent.EXTRA_SUBJECT,
					"Fire Cloud Support"
					);
					
					startActivity(Intent.createChooser(
					emailIntent,
					"ContaFire Cloud"
					));
					
				} catch (Exception e) {
					Toast.makeText(MainActivity.this,
					"No email application found.",
					Toast.LENGTH_SHORT).show();
				}
			}
		});
		
		doneButton.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				infoDialog.dismiss();
			}
		});
		
		root.addView(footer);
		
		infoDialog.setContentView(root);
		infoDialog.setCancelable(true);
		
		infoDialog.show();
		
		Window window = infoDialog.getWindow();
		
		if (window != null) {
			window.setBackgroundDrawable(
			new ColorDrawable(Color.TRANSPARENT)
			);
			
			int screenWidth = getResources()
			.getDisplayMetrics().widthPixels;
			
			int screenHeight = getResources()
			.getDisplayMetrics().heightPixels;
			
			int popupWidth = Math.min(
			screenWidth - infoPopupDp(28),
			infoPopupDp(440)
			);
			
			int popupHeight = Math.min(
			screenHeight - infoPopupDp(90),
			infoPopupDp(700)
			);
			
			window.setLayout(popupWidth, popupHeight);
			
			WindowManager.LayoutParams windowParams =
			window.getAttributes();
			
			windowParams.dimAmount = 0.75f;
			window.setAttributes(windowParams);
			
			window.addFlags(
			WindowManager.LayoutParams.FLAG_DIM_BEHIND
			);
		}
	}
	private int infoPopupDp(float value) {
		return (int) (value *
		getResources().getDisplayMetrics().density + 0.5f);
	}
	
	
	private TextView infoPopupText(
	String text,
	int size,
	int color,
	boolean bold
	) {
		TextView tv = new TextView(this);
		
		tv.setText(text);
		tv.setTextSize(size);
		tv.setTextColor(color);
		tv.setGravity(Gravity.CENTER_VERTICAL);
		tv.setIncludeFontPadding(true);
		
		if (bold) {
			tv.setTypeface(
			Typeface.create("sans-serif", Typeface.BOLD)
			);
		} else {
			tv.setTypeface(
			Typeface.create("sans-serif", Typeface.NORMAL)
			);
		}
		
		return tv;
	}
	
	
	private GradientDrawable infoPopupShape(
	int[] colors,
	int borderColor
	) {
		GradientDrawable shape = new GradientDrawable(
		GradientDrawable.Orientation.TL_BR,
		colors
		);
		
		shape.setCornerRadius(infoPopupDp(15));
		shape.setStroke(infoPopupDp(1), borderColor);
		
		return shape;
	}
	
	
	private void infoPopupAddCard(
	LinearLayout parent,
	String title,
	String message
	) {
		LinearLayout card = new LinearLayout(this);
		card.setOrientation(LinearLayout.VERTICAL);
		card.setPadding(
		infoPopupDp(14),
		infoPopupDp(13),
		infoPopupDp(14),
		infoPopupDp(14)
		);
		
		card.setBackground(infoPopupShape(
		new int[] {0xFF281A48, 0xFF19132D},
		0xFF594080
		));
		
		TextView titleText = infoPopupText(
		title,
		13,
		0xFFFFD84D,
		true
		);
		
		TextView messageText = infoPopupText(
		message,
		13,
		0xFFF0EAFE,
		false
		);
		
		messageText.setGravity(Gravity.TOP);
		messageText.setLineSpacing(infoPopupDp(4), 1.0f);
		messageText.setPadding(
		0,
		infoPopupDp(8),
		0,
		0
		);
		
		card.addView(titleText);
		card.addView(messageText);
		
		LinearLayout.LayoutParams cardParams =
		new LinearLayout.LayoutParams(
		ViewGroup.LayoutParams.MATCH_PARENT,
		ViewGroup.LayoutParams.WRAP_CONTENT
		);
		
		cardParams.bottomMargin = infoPopupDp(10);
		
		parent.addView(card, cardParams);
	}
	private void showFireCloudNotification(String title, String mes, int n_c) {
		
		String channelId = "fire_cloud_channel";
		int notificationId = 1001;
		
		NotificationManager manager =
		(NotificationManager) getSystemService(
		Context.NOTIFICATION_SERVICE
		);
		
		if (Build.VERSION.SDK_INT >= 26) {
			
			NotificationChannel channel =
			new NotificationChannel(
			channelId,
			"Fire Cloud Notifications",
			NotificationManager.IMPORTANCE_DEFAULT
			);
			
			manager.createNotificationChannel(channel);
		}
		
		Notification.Builder builder;
		
		if (Build.VERSION.SDK_INT >= 26) {
			builder = new Notification.Builder(this, channelId);
		} else {
			builder = new Notification.Builder(this);
		}
		
		builder.setSmallIcon(R.drawable.icon);
		builder.setContentTitle(title);
		builder.setContentText(mes);
		builder.setNumber(n_c);
		builder.setAutoCancel(false);
		
		manager.notify(notificationId, builder.build());
		
		
	}
	
	
	public void _pop() {
	}
	private void showTutorialsPopup() {
		
		final int purple = 0xFF38205F;
		final int purpleLight = 0xFF7040A0;
		final int gold = 0xFFFFC857;
		final int grey = 0xFF737080;
		final int dp = (int) (getResources().getDisplayMetrics().density + 0.5f);
		
		final int padding = 16 * dp;
		
		final android.app.Dialog dialog =
		new android.app.Dialog(this);
		
		dialog.requestWindowFeature(
		android.view.Window.FEATURE_NO_TITLE
		);
		
		android.widget.LinearLayout root =
		new android.widget.LinearLayout(this);
		
		root.setOrientation(
		android.widget.LinearLayout.VERTICAL
		);
		
		android.graphics.drawable.GradientDrawable rootBg =
		new android.graphics.drawable.GradientDrawable();
		
		rootBg.setColor(0xFFF8F6FB);
		rootBg.setCornerRadius(22 * dp);
		root.setBackground(rootBg);
		
		// HEADER
		android.widget.LinearLayout header =
		new android.widget.LinearLayout(this);
		
		header.setOrientation(
		android.widget.LinearLayout.VERTICAL
		);
		
		header.setPadding(
		padding, 22 * dp, padding, 22 * dp
		);
		
		android.graphics.drawable.GradientDrawable headerBg =
		new android.graphics.drawable.GradientDrawable(
		android.graphics.drawable.GradientDrawable.Orientation.LEFT_RIGHT,
		new int[] {0xFF281642, 0xFF67409B}
		);
		
		headerBg.setCornerRadii(new float[] {
			22 * dp, 22 * dp,
			22 * dp, 22 * dp,
			0, 0, 0, 0
		});
		
		header.setBackground(headerBg);
		
		android.widget.TextView brand =
		new android.widget.TextView(this);
		
		brand.setText("✦  FIRE CLOUD BUNDLES");
		brand.setTextColor(gold);
		brand.setTextSize(11);
		brand.setTypeface(null, android.graphics.Typeface.BOLD);
		
		header.addView(brand);
		
		android.widget.TextView heading =
		new android.widget.TextView(this);
		
		heading.setText("Tutorial Library");
		heading.setTextColor(0xFFFFFFFF);
		heading.setTextSize(25);
		heading.setTypeface(null, android.graphics.Typeface.BOLD);
		
		android.widget.LinearLayout.LayoutParams headingParams =
		new android.widget.LinearLayout.LayoutParams(-1, -2);
		
		headingParams.topMargin = 12 * dp;
		header.addView(heading, headingParams);
		
		android.widget.TextView subtitle =
		new android.widget.TextView(this);
		
		subtitle.setText(
		"Everything you need to know, all in one place."
		);
		
		subtitle.setTextColor(0xFFE8DFF4);
		subtitle.setTextSize(12);
		
		android.widget.LinearLayout.LayoutParams subtitleParams =
		new android.widget.LinearLayout.LayoutParams(-1, -2);
		
		subtitleParams.topMargin = 5 * dp;
		header.addView(subtitle, subtitleParams);
		
		root.addView(header);
		
		// CONTENT TITLE
		android.widget.LinearLayout content =
		new android.widget.LinearLayout(this);
		
		content.setOrientation(
		android.widget.LinearLayout.VERTICAL
		);
		
		content.setPadding(
		padding, 18 * dp, padding, 12 * dp
		);
		
		android.widget.TextView section =
		new android.widget.TextView(this);
		
		section.setText("AVAILABLE TUTORIALS");
		section.setTextColor(purpleLight);
		section.setTextSize(11);
		section.setTypeface(null, android.graphics.Typeface.BOLD);
		
		content.addView(section);
		
		final android.widget.TextView status =
		new android.widget.TextView(this);
		
		status.setText("Loading your tutorials...");
		status.setTextColor(grey);
		status.setTextSize(13);
		
		android.widget.LinearLayout.LayoutParams statusParams =
		new android.widget.LinearLayout.LayoutParams(-1, -2);
		
		statusParams.topMargin = 12 * dp;
		
		content.addView(status, statusParams);
		
		final android.widget.LinearLayout list =
		new android.widget.LinearLayout(this);
		
		list.setOrientation(
		android.widget.LinearLayout.VERTICAL
		);
		
		android.widget.ScrollView scroll =
		new android.widget.ScrollView(this);
		
		scroll.setFillViewport(false);
		scroll.setClipToPadding(false);
		
		scroll.setPadding(0, 8 * dp, 0, 5 * dp);
		
		scroll.addView(list);
		
		content.addView(
		scroll,
		new android.widget.LinearLayout.LayoutParams(
		-1, 0, 1.0f
		)
		);
		
		root.addView(
		content,
		new android.widget.LinearLayout.LayoutParams(
		-1, 0, 1.0f
		)
		);
		
		// FOOTER
		android.widget.TextView footer =
		new android.widget.TextView(this);
		
		footer.setText("Tap a tutorial card to start learning.");
		footer.setTextColor(grey);
		footer.setTextSize(11);
		footer.setGravity(android.view.Gravity.CENTER);
		footer.setPadding(10 * dp, 10 * dp, 10 * dp, 15 * dp);
		
		root.addView(footer);
		
		dialog.setContentView(root);
		dialog.show();
		
		if (dialog.getWindow() != null) {
			dialog.getWindow().setBackgroundDrawable(
			new android.graphics.drawable.ColorDrawable(
			android.graphics.Color.TRANSPARENT
			)
			);
			
			dialog.getWindow().setLayout(
			(int) (getResources().getDisplayMetrics().widthPixels * 0.92),
			(int) (getResources().getDisplayMetrics().heightPixels * 0.78)
			);
		}
		
		// LOAD FIREBASE TUTORIALS
		com.google.firebase.database.DatabaseReference ref =
		com.google.firebase.database.FirebaseDatabase
		.getInstance()
		.getReference("tutorials");
		
		ref.addListenerForSingleValueEvent(
		new com.google.firebase.database.ValueEventListener() {
			
			@Override
			public void onDataChange(
			com.google.firebase.database.DataSnapshot snapshot
			) {
				
				list.removeAllViews();
				
				int count = 0;
				
				for (
				com.google.firebase.database.DataSnapshot item
				: snapshot.getChildren()
				) {
					
					String title =
					item.child("tile").getValue(String.class);
					
					if (title == null) {
						title = item.child("title").getValue(String.class);
					}
					
					String description =
					item.child("description").getValue(String.class);
					
					if (description == null) {
						description =
						item.child("discription").getValue(String.class);
					}
					
					String link =
					item.child("link").getValue(String.class);
					
					if (title == null || link == null) {
						continue;
					}
					
					final String tutorialLink = link.trim();
					
					if (!tutorialLink.startsWith("https://")
					&& !tutorialLink.startsWith("http://")) {
						continue;
					}
					
					final String tutorialTitle = title;
					String tutorialDescription =
					description == null ? "" : description;
					
					// TUTORIAL CARD
					android.widget.LinearLayout card =
					new android.widget.LinearLayout(
					MainActivity.this
					);
					
					card.setOrientation(
					android.widget.LinearLayout.VERTICAL
					);
					
					card.setPadding(
					15 * dp, 15 * dp, 15 * dp, 15 * dp
					);
					
					android.graphics.drawable.GradientDrawable cardBg =
					new android.graphics.drawable.GradientDrawable();
					
					cardBg.setColor(0xFFFFFFFF);
					cardBg.setCornerRadius(16 * dp);
					cardBg.setStroke(1 * dp, 0xFFE9E2F0);
					
					card.setBackground(cardBg);
					card.setElevation(2 * dp);
					
					android.widget.LinearLayout.LayoutParams cardParams =
					new android.widget.LinearLayout.LayoutParams(
					-1, -2
					);
					
					cardParams.bottomMargin = 12 * dp;
					
					list.addView(card, cardParams);
					
					// TITLE ROW
					android.widget.LinearLayout titleRow =
					new android.widget.LinearLayout(
					MainActivity.this
					);
					
					titleRow.setOrientation(
					android.widget.LinearLayout.HORIZONTAL
					);
					
					titleRow.setGravity(
					android.view.Gravity.CENTER_VERTICAL
					);
					
					android.widget.TextView playIcon =
					new android.widget.TextView(
					MainActivity.this
					);
					
					playIcon.setText("▶");
					playIcon.setTextColor(purpleLight);
					playIcon.setTextSize(14);
					playIcon.setGravity(
					android.view.Gravity.CENTER
					);
					
					android.graphics.drawable.GradientDrawable iconBg =
					new android.graphics.drawable.GradientDrawable();
					
					iconBg.setColor(0xFFF0E7FA);
					iconBg.setCornerRadius(11 * dp);
					
					playIcon.setBackground(iconBg);
					playIcon.setPadding(
					13 * dp, 12 * dp, 13 * dp, 12 * dp
					);
					
					titleRow.addView(playIcon);
					
					android.widget.TextView titleView =
					new android.widget.TextView(
					MainActivity.this
					);
					
					titleView.setText(tutorialTitle);
					titleView.setTextColor(0xFF30213F);
					titleView.setTextSize(15);
					titleView.setTypeface(
					null,
					android.graphics.Typeface.BOLD
					);
					
					android.widget.LinearLayout.LayoutParams titleParams =
					new android.widget.LinearLayout.LayoutParams(
					0, -2, 1.0f
					);
					
					titleParams.leftMargin = 12 * dp;
					
					titleRow.addView(titleView, titleParams);
					card.addView(titleRow);
					
					// DESCRIPTION
					android.widget.TextView descriptionView =
					new android.widget.TextView(
					MainActivity.this
					);
					
					descriptionView.setText(tutorialDescription);
					descriptionView.setTextColor(grey);
					descriptionView.setTextSize(12);
					descriptionView.setLineSpacing(2 * dp, 1.0f);
					
					android.widget.LinearLayout.LayoutParams descParams =
					new android.widget.LinearLayout.LayoutParams(
					-1, -2
					);
					
					descParams.topMargin = 12 * dp;
					
					card.addView(descriptionView, descParams);
					
					// GOLD DIVIDER
					android.view.View divider =
					new android.view.View(
					MainActivity.this
					);
					
					divider.setBackgroundColor(0xFFF1E2BB);
					
					android.widget.LinearLayout.LayoutParams dividerParams =
					new android.widget.LinearLayout.LayoutParams(
					-1, 1 * dp
					);
					
					dividerParams.topMargin = 13 * dp;
					dividerParams.bottomMargin = 11 * dp;
					
					card.addView(divider, dividerParams);
					
					// OPEN BUTTON
					android.widget.TextView open =
					new android.widget.TextView(
					MainActivity.this
					);
					
					open.setText("WATCH TUTORIAL     →");
					open.setTextColor(purpleLight);
					open.setTextSize(11);
					open.setTypeface(
					null,
					android.graphics.Typeface.BOLD
					);
					
					card.addView(open);
					
					card.setOnClickListener(
					new android.view.View.OnClickListener() {
						
						@Override
						public void onClick(
						android.view.View view
						) {
							
							try {
								
								android.content.Intent intent =
								new android.content.Intent(
								android.content.Intent.ACTION_VIEW,
								android.net.Uri.parse(tutorialLink)
								);
								
								startActivity(intent);
								
							} catch (Exception e) {
								
								android.widget.Toast.makeText(
								MainActivity.this,
								"Unable to open this tutorial.",
								android.widget.Toast.LENGTH_SHORT
								).show();
							}
						}
					}
					);
					
					// CARD ENTRANCE ANIMATION
					card.setAlpha(0f);
					card.setTranslationY(15 * dp);
					
					card.animate()
					.alpha(1f)
					.translationY(0f)
					.setDuration(300)
					.setStartDelay(count * 70L)
					.start();
					
					count++;
				}
				
				if (count == 0) {
					
					status.setText(
					"No tutorials are available at the moment."
					);
					
				} else {
					
					status.setText(
					count + " tutorials available"
					);
				}
			}
			
			@Override
			public void onCancelled(
			com.google.firebase.database.DatabaseError error
			) {
				
				status.setText(
				"Unable to load tutorials. Please try again."
				);
			}
		}
		);
		
	}
	
	
	public void _refresh() {
		
	}
	
}