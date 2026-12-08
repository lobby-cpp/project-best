package com.lobby.signals;

import android.animation.*;
import android.app.*;
import android.app.Activity;
import android.content.*;
import android.content.SharedPreferences;
import android.content.res.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.media.*;
import android.net.*;
import android.os.*;
import android.text.*;
import android.text.style.*;
import android.util.*;
import android.view.*;
import android.view.View;
import android.view.View.*;
import android.view.animation.*;
import android.webkit.*;
import android.widget.*;
import android.widget.ArrayAdapter;
import android.widget.BaseAdapter;
import android.widget.ListView;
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
import java.text.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.regex.*;
import org.json.*;

public class ServiceActivity extends AppCompatActivity {
	
	private FirebaseDatabase _firebase = FirebaseDatabase.getInstance();
	
	private ServiceBinding binding;
	private String id = "";
	private HashMap<String, Object> data = new HashMap<>();
	private String mid = "";
	
	private ArrayList<HashMap<String, Object>> nap = new ArrayList<>();
	
	private DatabaseReference db = _firebase.getReference("services");
	private ChildEventListener _db_child_listener;
	private SharedPreferences sp;
	private Calendar cal = Calendar.getInstance();
	
	@Override
	protected void onCreate(Bundle _savedInstanceState) {
		super.onCreate(_savedInstanceState);
		binding = ServiceBinding.inflate(getLayoutInflater());
		setContentView(binding.getRoot());
		initialize(_savedInstanceState);
		FirebaseApp.initializeApp(this);
		initializeLogic();
	}
	
	private void initialize(Bundle _savedInstanceState) {
		sp = getSharedPreferences("userid", Activity.MODE_PRIVATE);
		
		binding.materialbutton1.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View _view) {
				if ("".equals(binding.edittext1.getText().toString().trim())) {
					binding.edittext1.setError("Please enter message to send");
				} else {
					mid = db.push().getKey();
					cal = Calendar.getInstance();
					data = new HashMap<>();
					data.put("time", new SimpleDateFormat("YY/MM/DD  hh:mm:ss").format(cal.getTime()));
					data.put("message", binding.edittext1.getText().toString().trim());
					data.put("sender", id);
					data.put("id", mid);
					db.child(mid).updateChildren(data);
					data.clear();
				}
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
						_refresh();
						sp.edit().putString("total messages", String.valueOf((long)(nap.size()))).commit();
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
						_refresh();
						sp.edit().putString("total messages", String.valueOf((long)(nap.size()))).commit();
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
						_refresh();
						sp.edit().putString("total messages", String.valueOf((long)(nap.size()))).commit();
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
	}
	
	private void initializeLogic() {
		id = sp.getString("userid", "");
		db = _firebase.getReference("services/"+id);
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
				_refresh();
				sp.edit().putString("total messages", String.valueOf((long)(nap.size()))).commit();
			}
			@Override
			public void onCancelled(DatabaseError _databaseError) {
			}
		});
	}
	
	public void _refresh() {
		binding.listview1.setAdapter(new Listview1Adapter(nap));
		((BaseAdapter)binding.listview1.getAdapter()).notifyDataSetChanged();
		if (nap.size() > 0) {
			binding.listview1.smoothScrollToPosition((int)(nap.size() - 1));
		}
	}
	
	public class Listview1Adapter extends BaseAdapter {
		
		ArrayList<HashMap<String, Object>> _data;
		
		public Listview1Adapter(ArrayList<HashMap<String, Object>> _arr) {
			_data = _arr;
		}
		
		@Override
		public int getCount() {
			return _data.size();
		}
		
		@Override
		public HashMap<String, Object> getItem(int _index) {
			return _data.get(_index);
		}
		
		@Override
		public long getItemId(int _index) {
			return _index;
		}
		
		@Override
		public View getView(final int _position, View _v, ViewGroup _container) {
			ServBinding binding = ServBinding.inflate(getLayoutInflater());
			View _view = binding.getRoot();
			
			if (_data.get((int)_position).containsKey("sender")) {
				if (_data.get((int)_position).get("sender").toString().equals(id)) {
					binding.linear3.setGravity(Gravity.CENTER_VERTICAL | Gravity.RIGHT);
					binding.cardview1.setBackgroundColor(0xFF0D47A1);
					binding.cardview1.setElevation((float)5);
					binding.cardview1.setBackground(new GradientDrawable() { public GradientDrawable getIns(int a, int b) { this.setCornerRadius(a); this.setColor(b); return this; } }.getIns((int)20, 0xFF0D47A1));
				} else {
					binding.linear3.setGravity(Gravity.CENTER_VERTICAL | Gravity.LEFT);
					binding.cardview1.setBackgroundColor(0xFF81D4FA);
					binding.linear2.setGravity(Gravity.CENTER_VERTICAL | Gravity.LEFT);
					binding.cardview1.setBackground(new GradientDrawable() { public GradientDrawable getIns(int a, int b) { this.setCornerRadius(a); this.setColor(b); return this; } }.getIns((int)20, 0xFF81D4FA));
					binding.cardview1.setElevation((float)5);
				}
			}
			if (_data.get((int)_position).containsKey("message")) {
				binding.textview1.setText(_data.get((int)_position).get("message").toString());
			}
			if (_data.get((int)_position).containsKey("time")) {
				binding.textview2.setText(_data.get((int)_position).get("time").toString());
			}
			
			return _view;
		}
	}
}