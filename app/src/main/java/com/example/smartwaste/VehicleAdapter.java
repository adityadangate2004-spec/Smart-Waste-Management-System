package com.example.smartwaste;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class VehicleAdapter extends RecyclerView.Adapter<VehicleAdapter.ViewHolder> {

    Context context;
    List<Vehicle> vehicleList;
    boolean isAdmin;

    public VehicleAdapter(Context context, List<Vehicle> vehicleList, boolean isAdmin) {
        this.context = context;
        this.vehicleList = vehicleList;
        this.isAdmin = isAdmin;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(context).inflate(R.layout.vehicle_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {

        Vehicle vehicle = vehicleList.get(position);

        holder.tvVehicleNumber.setText("Vehicle: " + vehicle.getVehicle_number());
        holder.tvDriverName.setText("Driver: " + vehicle.getDriver_name());
        holder.tvStatus.setText("Status: " + vehicle.getStatus());

        // Track Truck button
        holder.btnShowMap.setOnClickListener(v -> {

            Intent intent = new Intent(context, UserMapActivity.class);
            intent.putExtra("vehicle_number", vehicle.getVehicle_number());
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            context.startActivity(intent);
        });

        // Admin controls
        if(isAdmin){
            holder.btnUpdateStatus.setVisibility(View.VISIBLE);
            holder.btnDelete.setVisibility(View.VISIBLE);
        }else{
            holder.btnUpdateStatus.setVisibility(View.GONE);
            holder.btnDelete.setVisibility(View.GONE);
        }

        holder.btnUpdateStatus.setOnClickListener(v -> showStatusDialog(vehicle));

        holder.btnDelete.setOnClickListener(v -> {

            String url = "http://10.199.118.148/waste_api/delete_vehicle.php";

            StringRequest request = new StringRequest(Request.Method.POST, url,
                    response -> {

                        Toast.makeText(context,"Vehicle Deleted",Toast.LENGTH_SHORT).show();

                        vehicleList.remove(position);
                        notifyDataSetChanged();

                    },
                    error -> Toast.makeText(context,"Delete Failed",Toast.LENGTH_SHORT).show()
            ){
                protected Map<String,String> getParams(){
                    Map<String,String> params = new HashMap<>();
                    params.put("vehicle_id", String.valueOf(vehicle.getVehicle_id()));
                    return params;
                }
            };

            RequestQueue queue = Volley.newRequestQueue(context);
            queue.add(request);

        });
    }

    @Override
    public int getItemCount() {
        return vehicleList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvVehicleNumber, tvDriverName, tvStatus;
        Button btnUpdateStatus, btnDelete, btnShowMap;

        public ViewHolder(View itemView) {
            super(itemView);

            tvVehicleNumber = itemView.findViewById(R.id.tvVehicleNumber);
            tvDriverName = itemView.findViewById(R.id.tvDriverName);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            btnUpdateStatus = itemView.findViewById(R.id.btnUpdateStatus);

            btnDelete = itemView.findViewById(R.id.btnDelete);
            btnShowMap = itemView.findViewById(R.id.btnShowMap);
        }
    }

    private void showStatusDialog(Vehicle vehicle) {

        AlertDialog.Builder builder = new AlertDialog.Builder(context);

        View view = LayoutInflater.from(context).inflate(R.layout.status_dialog, null);

        Spinner spinnerStatus = view.findViewById(R.id.spinnerStatus);
        Button btnUpdate = view.findViewById(R.id.btnUpdate);

        String[] statusOptions = {"Active", "On Route", "Completed", "Delayed"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(context,
                android.R.layout.simple_spinner_dropdown_item, statusOptions);

        spinnerStatus.setAdapter(adapter);

        builder.setView(view);

        AlertDialog dialog = builder.create();
        dialog.show();

        btnUpdate.setOnClickListener(v -> {

            String selectedStatus = spinnerStatus.getSelectedItem().toString();

            updateVehicleStatus(vehicle.getVehicle_id(), selectedStatus);

            dialog.dismiss();
        });
    }

    private void updateVehicleStatus(String vehicle_id, String status) {

        String url = "http://10.199.118.148/waste_api/update_vehicle_status.php";

        StringRequest request = new StringRequest(Request.Method.POST, url,

                response -> Toast.makeText(context, response, Toast.LENGTH_SHORT).show(),

                error -> Toast.makeText(context, "Update Failed", Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() {

                Map<String, String> params = new HashMap<>();

                params.put("vehicle_id", vehicle_id);
                params.put("status", status);

                return params;
            }
        };

        Volley.newRequestQueue(context).add(request);
    }
}