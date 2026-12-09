package com.lobby.signals;

import android.animation.*;
import android.app.*;
import android.app.Activity;
import android.content.*;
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
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import com.google.firebase.FirebaseApp;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.GenericTypeIndicator;
import com.google.firebase.database.ValueEventListener;
import com.lobby.signals.databinding.*;
import java.io.*;
import java.io.InputStream;
import java.text.*;
import java.util.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.regex.*;
import org.json.*;

public class AdminActivity extends AppCompatActivity {
	
	private FirebaseDatabase _firebase = FirebaseDatabase.getInstance();
	
	private AdminBinding binding;
	private HashMap<String, Object> data = new HashMap<>();
	
	private ArrayList<HashMap<String, Object>> ads = new ArrayList<>();
	private ArrayList<String> keys = new ArrayList<>();
	
	private DatabaseReference db = _firebase.getReference("admins");
	private ChildEventListener _db_child_listener;
	private RequestNetwork net;
	private RequestNetwork.RequestListener _net_request_listener;
	private SharedPreferences sp;
	private Intent i = new Intent();
	private DatabaseReference users = _firebase.getReference("users");
	private ChildEventListener _users_child_listener;
	private SharedPreferences userid;
	
	@Override
	protected void onCreate(Bundle _savedInstanceState) {
		super.onCreate(_savedInstanceState);
		binding = AdminBinding.inflate(getLayoutInflater());
		setContentView(binding.getRoot());
		initialize(_savedInstanceState);
		FirebaseApp.initializeApp(this);
		initializeLogic();
	}
	
	private void initialize(Bundle _savedInstanceState) {
		net = new RequestNetwork(this);
		sp = getSharedPreferences("admin", Activity.MODE_PRIVATE);
		userid = getSharedPreferences("userid", Activity.MODE_PRIVATE);
		
		binding.materialbutton1.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View _view) {
				if (binding.edittext1.getText().toString().trim().equals("")) {
					binding.edittext1.setError("Please enter an admin's name");
				} else {
					net.startRequestNetwork(RequestNetworkController.GET, "https://Google.com", "A", _net_request_listener);
					binding.materialbutton1.setText("Checking..");
					binding.edittext1.setEnabled(false);
					binding.materialbutton1.setEnabled(false);
				}
			}
		});
		
		_db_child_listener = new ChildEventListener() {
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
		db.addChildEventListener(_db_child_listener);
		
		_net_request_listener = new RequestNetwork.RequestListener() {
			@Override
			public void onResponse(String _param1, String _param2, HashMap<String, Object> _param3) {
				final String _tag = _param1;
				final String _response = _param2;
				final HashMap<String, Object> _responseHeaders = _param3;
				final String enteredAdmin = binding.edittext1.getText().toString().trim();
				
				if (enteredAdmin.isEmpty()) {
					binding.edittext1.setError("Please enter a valid admin");
					binding.edittext1.setEnabled(true);
					binding.materialbutton1.setEnabled(true);
					binding.materialbutton1.setText("Activate");
					return;
				}
				
				db.child(enteredAdmin).addListenerForSingleValueEvent(new ValueEventListener() {
					@Override
					public void onDataChange(DataSnapshot _dataSnapshot) {
						if (_dataSnapshot.exists()) {
							final String newUserId = "FrCl-" + users.push().getKey() + "-client";
							final HashMap<String, Object> newUserData = new HashMap<>();
							newUserData.put("admin", enteredAdmin);
							newUserData.put("uid", newUserId);
							newUserData.put("availableBalanceMb", 400);
							newUserData.put("starterBalanceGranted", true);
							newUserData.put("starterRedeemed", false);
							
							users.child(newUserId).updateChildren(newUserData)
							.addOnCompleteListener(new com.google.android.gms.tasks.OnCompleteListener<Void>() {
								@Override
								public void onComplete(com.google.android.gms.tasks.Task<Void> task) {
									if (task.isSuccessful()) {
										userid.edit().putString("userid", newUserId).commit();
										sp.edit().putString("admin", enteredAdmin).apply();
										SketchwareUtil.showMessage(getApplicationContext(), "Welcome! Your free 400 MB starter balance is ready.");
										i.setClass(getApplicationContext(), LoadActivity.class);
										startActivity(i);
										finish();
									} else {
										SketchwareUtil.showMessage(getApplicationContext(), "Could not create your account: " + task.getException().getMessage());
										binding.edittext1.setEnabled(true);
										binding.materialbutton1.setEnabled(true);
										binding.materialbutton1.setText("Activate");
									}
								}
							});
						} else {
							binding.edittext1.setError("Please enter a valid admin");
							binding.edittext1.setEnabled(true);
							binding.materialbutton1.setEnabled(true);
							binding.materialbutton1.setText("Activate");
						}
					}
					
					@Override
					public void onCancelled(DatabaseError _databaseError) {
						SketchwareUtil.showMessage(getApplicationContext(), "Error: " + _databaseError.getMessage());
						binding.edittext1.setEnabled(true);
						binding.materialbutton1.setEnabled(true);
						binding.materialbutton1.setText("Activate");
					}
				});
			}
			
			@Override
			public void onErrorResponse(String _param1, String _param2) {
				final String _tag = _param1;
				final String _message = _param2;
				binding.edittext1.setError("Please check your connection and try again");
				binding.edittext1.setEnabled(true);
				binding.materialbutton1.setEnabled(true);
				binding.materialbutton1.setText("Activate");
			}
		};
		
		_users_child_listener = new ChildEventListener() {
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
		users.addChildEventListener(_users_child_listener);
	}
	
	private void initializeLogic() {
		if (sp.contains("admin")) {
			i.setClass(getApplicationContext(), LoadActivity.class);
			startActivity(i);
			finish();
		}
	}
	
}