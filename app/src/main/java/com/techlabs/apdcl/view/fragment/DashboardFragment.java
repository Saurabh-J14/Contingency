package com.techlabs.apdcl.view.fragment;

import android.animation.ValueAnimator;
import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.animation.DecelerateInterpolator;
import android.widget.Button;
import android.widget.TextView;

import com.airbnb.lottie.LottieAnimationView;
import com.google.android.material.snackbar.Snackbar;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.techlabs.apdcl.R;
import com.techlabs.apdcl.Utils.PrefManager;
import com.techlabs.apdcl.Utils.ResponseDataUtils;
import com.techlabs.apdcl.databinding.FragmentDashboardBinding;
import com.techlabs.apdcl.models.dashboard.DatabaseModel;
import com.techlabs.apdcl.retrofit.ApiInterface;
import com.techlabs.apdcl.retrofit.RetrofitClient;
import com.techlabs.apdcl.view.activity.LoginActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DashboardFragment extends Fragment {

    public FragmentDashboardBinding binding;
    private PrefManager prefManager;

    public DashboardFragment() {}


    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();

    }
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        prefManager = new PrefManager(requireContext());
        binding.toolbar.setTitle("Dashboard");
        binding.toolbar.inflateMenu(R.menu.dashboard_menu);
        binding.shimmerView.startShimmer();

        MenuItem profileItem = binding.toolbar.getMenu().findItem(R.id.menu_profile);
        MenuItem featuresItem = binding.toolbar.getMenu().findItem(R.id.menu_features);
        featuresItem.getIcon().setTint(getResources().getColor(R.color.white));


        if (profileItem != null) {
            profileItem.setActionView(R.layout.profile);
            View profileView = profileItem.getActionView();

            TextView userLetter = profileView.findViewById(R.id.userProfile);
            String name = prefManager.getName();
            userLetter.setText(name != null && !name.isEmpty()
                    ? name.substring(0, 1).toUpperCase() : "U");
        } else {
            Log.e("DashboardFragment", "menu_profile item NOT FOUND");
        }
        binding.swipeRefresh.setColorSchemeResources(R.color.blue, R.color.fuse_color);
        binding.toolbar.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();

            if (item.getItemId() == R.id.menu_features) {

                Fragment fragment = requireActivity()
                        .getSupportFragmentManager()
                        .findFragmentById(R.id.main);

                if (fragment != null) {
                    requireActivity()
                            .getSupportFragmentManager()
                            .beginTransaction()
                            .hide(fragment)
                            .commit();
                }

                requireActivity().findViewById(R.id.loadNetworkBtn)
                        .setVisibility(View.VISIBLE);

                return true;
            }

            if (id == R.id.menu_profile) {
                return true;
            }
            return false;
        });
        binding.swipeRefresh.setOnRefreshListener(this::getDashboardData);

        if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(requireContext())) {
            getDashboardData();
        } else {

            final Dialog dialog = new Dialog(requireContext());
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setContentView(R.layout.no_internet_dialog);

            Objects.requireNonNull(dialog.getWindow())
                    .setBackgroundDrawable(requireContext().getDrawable(R.drawable.pop_background));

            LottieAnimationView lottieAnimationView = dialog.findViewById(R.id.animation_view);
            Button retryBtn = dialog.findViewById(R.id.btnDialog);

            lottieAnimationView.playAnimation();

            retryBtn.setOnClickListener(v -> {
                if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(requireContext())) {
                    getDashboardData();
                    dialog.dismiss();
                }
            });

            dialog.setCanceledOnTouchOutside(false);
            dialog.setCancelable(false);
            dialog.show();
        }
    }
    private void getDashboardData() {
        binding.dashboardLayout.setVisibility(View.GONE);
        binding.shimmerView.setVisibility(View.VISIBLE);
        binding.shimmerView.startShimmer();

        ApiInterface apiInterface = RetrofitClient.getClient().create(ApiInterface.class);

        JsonObject jsonObject = new JsonObject();
        jsonObject.add("NetworkId", new JsonArray());
        jsonObject.addProperty("UserType", prefManager.getUserType());
        jsonObject.addProperty("Project", "MSEDCL");
        jsonObject.addProperty("Group5", "");
        jsonObject.addProperty("Group4", "");
        jsonObject.addProperty("Group3", "");
        jsonObject.addProperty("Group2", "");
        jsonObject.addProperty("Group1", "");
        jsonObject.addProperty("DashBoardType", "Main");
        jsonObject.addProperty("CYMDBNET", "");
        jsonObject.addProperty("Mode", "Mobile");

        Call<DatabaseModel> call = apiInterface.DatabaseList(
                "Bearer " + prefManager.getAccessToken(),
                jsonObject
        );

        call.enqueue(new Callback<DatabaseModel>() {
            @Override
            public void onResponse(@NonNull Call<DatabaseModel> call, @NonNull Response<DatabaseModel> response) {
                binding.swipeRefresh.setRefreshing(false);
                binding.dashboardLayout.setVisibility(View.VISIBLE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);

                if (response.code() == 200 && response.body() != null) {
                    DatabaseModel.Output data = response.body().getOutput();

                    valueAnimator(binding.txtActualKva, data.getCustomeraLoad() != null ? data.getCustomeraLoad().getActualKVA() : 0.0, 1000);
                    valueAnimator(binding.txtConnectedKva, data.getCustomeraLoad() != null ? data.getCustomeraLoad().getConnectedKVA() : 0.0, 1000);
                    valueAnimator(binding.txtCustomer, data.getCustomerCountall() != null ? data.getCustomerCountall().getConsumerCount() : 0, 1000);
                    valueAnimator(binding.txtSubstation, data.getNetworkinfo() != null ? data.getNetworkinfo().getGroup1Count() : 0, 1000);
                    valueAnimator(binding.txtFeeder, data.getNetworkinfo() != null ? data.getNetworkinfo().getNetworkIdCount() : 0, 1000);
                    valueAnimator(binding.txtDtCount, data.getDTCount() != null ? data.getDTCount().getDTCount() : 0, 1000);

                    double cableLength = data.getCableLen() != null ? data.getCableLen().getLength() : 0.0;
                    double overheadLength = data.getOverheadlen() != null ? data.getOverheadlen().getLength() : 0.0;
                    double totalLength = cableLength + overheadLength;

                    valueAnimator(binding.txtCableLength, cableLength, 1000);
                    valueAnimator(binding.txtOverHeadLength, overheadLength, 1000);
                    valueAnimator(binding.txtTotalLength, totalLength, 1000);

                    updatePoleChart(String.valueOf(data.getNetworkinfo().getNetworkIdCount()), String.valueOf(data.getNetworkinfo().getGroup1Count()), String.valueOf(data.getNetworkinfo().getGroup2Count()));

                } else if (response.code() == 401) {
                    prefManager.setIsUserLogin(false);
                    startActivity(new Intent(requireActivity(), LoginActivity.class));
                    requireActivity().finish();
                } else {
                    Snackbar.make(binding.getRoot(),
                            response.message() + " - " + response.code(),
                            Snackbar.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<DatabaseModel> call, @NonNull Throwable t) {
                binding.dashboardLayout.setVisibility(View.VISIBLE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                Snackbar.make(binding.getRoot(), "Something went wrong. Try again.", Snackbar.LENGTH_LONG).show();
            }
        });
    }
    private void valueAnimator(final TextView textView, double targetValue, int duration) {
        ValueAnimator animator = ValueAnimator.ofFloat(0f, (float) targetValue);
        animator.setDuration(duration);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(animation -> {
            float animatedValue = (float) animation.getAnimatedValue();
            if (textView.getId() == R.id.txtCableLength || textView.getId() == R.id.txtOverHeadLength
                    || textView.getId() == R.id.txtTotalLength) {
                textView.setText(String.format("%.2f km", animatedValue));
            } else {
                textView.setText(String.valueOf(Math.round(animatedValue)));
            }
        });
        animator.start();
    }
    private void updatePoleChart(String feeder, String substation, String s) {

        List<Float> values = new ArrayList<>();
        values.add((float) Integer.parseInt(feeder));
        values.add((float) Integer.parseInt(substation));
        values.add((float) Integer.parseInt(s));

        List<Integer> colors = new ArrayList<>();
        colors.add(getColorCompat(R.color.feeder));
        colors.add(getColorCompat(R.color.sub_station));
        colors.add(getColorCompat(R.color.division));

        List<String> labels = new ArrayList<>();
        labels.add("Feeder");
        labels.add("SubStation");
        labels.add("Division");

        binding.poleChart.setData(values, colors, labels);
    }

    private int getColorCompat(int id) {
        return requireContext().getResources().getColor(id);
    }

}
