package com.example.waterquality;

import android.animation.ValueAnimator;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class MainActivity extends AppCompatActivity {

    TextView txtAlert, txtPh, txtTurbidity, txtConductivity;

    // SAFE LIMITS
    final float PH_MIN = 6.5f;
    final float PH_MAX = 8.5f;
    final float TURBIDITY_MAX = 5.0f;
    final float CONDUCTIVITY_MAX = 500.0f;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        txtAlert = findViewById(R.id.txtAlert);
        txtPh = findViewById(R.id.txtPh);
        txtTurbidity = findViewById(R.id.txtTurbidity);
        txtConductivity = findViewById(R.id.txtConductivity);

        DatabaseReference ref =
                FirebaseDatabase.getInstance().getReference("waterdata");

        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                Float ph = snapshot.child("ph").getValue(Float.class);
                Float turbidity = snapshot.child("turbidity").getValue(Float.class);
                Float conductivity = snapshot.child("conductivity").getValue(Float.class);

                Log.d("FIREBASE", "ph=" + ph + " turb=" + turbidity + " cond=" + conductivity);

                if (ph == null || turbidity == null || conductivity == null) {
                    return;
                }

                animateValue(txtPh, "pH: ", ph, "");
                animateValue(txtTurbidity, "Turbidity: ", turbidity, "");
                animateValue(txtConductivity, "Conductivity: ", conductivity, "");

                updateSensorColors(ph, turbidity, conductivity);
                updateOverallStatus(ph, turbidity, conductivity);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("FIREBASE", error.getMessage());
            }
        });
    }

    private void animateValue(TextView textView, String label, float value, String unit) {
        ValueAnimator animator = ValueAnimator.ofFloat(0, value);
        animator.setDuration(500);
        animator.addUpdateListener(animation -> {
            float animatedValue = (float) animation.getAnimatedValue();
            textView.setText(label + String.format("%.2f", animatedValue) + unit);
        });
        animator.start();
    }

    private void updateSensorColors(float ph, float turbidity, float conductivity) {

        txtPh.setTextColor((ph < PH_MIN || ph > PH_MAX) ? Color.RED : Color.WHITE);
        txtTurbidity.setTextColor((turbidity > TURBIDITY_MAX) ? Color.RED : Color.WHITE);
        txtConductivity.setTextColor((conductivity > CONDUCTIVITY_MAX) ? Color.RED : Color.WHITE);
    }

    private void updateOverallStatus(float ph, float turbidity, float conductivity) {

        boolean danger =
                ph < PH_MIN || ph > PH_MAX ||
                        turbidity > TURBIDITY_MAX ||
                        conductivity > CONDUCTIVITY_MAX;

        if (danger) {
            txtAlert.setText("WATER STATUS: DANGER");
            txtAlert.setBackgroundColor(Color.parseColor("#D32F2F"));
        } else {
            txtAlert.setText("WATER STATUS: NORMAL");
            txtAlert.setBackgroundColor(Color.parseColor("#2E7D32"));
        }
    }
}
