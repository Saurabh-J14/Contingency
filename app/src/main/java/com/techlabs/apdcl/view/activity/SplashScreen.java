package com.techlabs.apdcl.view.activity;

import static com.techlabs.apdcl.Utils.Config.networkIdList;

import android.annotation.SuppressLint;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.RotateAnimation;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.snackbar.Snackbar;
import com.techlabs.apdcl.DataBase.Room.NetworkDBAdaptor;
import com.techlabs.apdcl.R;
import com.techlabs.apdcl.Utils.PrefManager;
import com.techlabs.apdcl.databinding.ActivitySplashScreenBinding;
import com.techlabs.apdcl.models.NetworkListResponse;
import com.techlabs.apdcl.models.NetworkResponse;
import com.techlabs.apdcl.retrofit.ApiInterface;
import com.techlabs.apdcl.retrofit.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

@SuppressLint("CustomSplashScreen")
public class SplashScreen extends AppCompatActivity {
    private ActivitySplashScreenBinding binding;
    private PrefManager prefManager;

    @SuppressLint("NewApi")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySplashScreenBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
//        NetworkDBAdaptor.getInstance(SplashScreen.this).deletedataforNetwork();

        prefManager = new PrefManager(SplashScreen.this);
        boolean isFirstTimeUser = prefManager.getIsFirstTimeUser();

        if (!isFirstTimeUser) {
            startActivity(new Intent(SplashScreen.this, MainActivity.class));
            SplashScreen.this.finish();
            finish();
        } else {
            boolean hasLoggedIn = prefManager.getIsUserLogin();
            if (!hasLoggedIn) {
                startActivity(new Intent(SplashScreen.this, LoginActivity.class));
                finish();
            } else {
                RotateAnimation rotate = new RotateAnimation(90, 360, Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f);
                rotate.setDuration(300);
                rotate.setRepeatCount(Animation.INFINITE);
                Animation fadeIn = AnimationUtils.loadAnimation(this, com.techlabs.apdcl.R.anim.fade_in);
                Animation scaleFadeIn = AnimationUtils.loadAnimation(this, com.techlabs.apdcl.R.anim.scale_fade_in);
                binding.tech.startAnimation(scaleFadeIn);
                fadeIn.setStartOffset(500);
                binding.t1.startAnimation(fadeIn);
                binding.t2.startAnimation(fadeIn);
                binding.v1.startAnimation(fadeIn);
                binding.v2.startAnimation(fadeIn);
                binding.img.startAnimation(AnimationUtils.loadAnimation(SplashScreen.this, R.anim.rotate));
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        startActivity(new Intent(SplashScreen.this, DropDownActivity.class));
                        finish();
                    }
                }, 2000);

               /* if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(SplashScreen.this)) {
                    callApi();
                } else {
                    final Dialog dialog = new Dialog(SplashScreen.this);
                    dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                    dialog.setContentView(R.layout.no_internet_dialog);
                    dialog.getWindow().setBackgroundDrawable(SplashScreen.this.getDrawable(R.drawable.pop_background));
                    LottieAnimationView lottieAnimationView = dialog.findViewById(R.id.animation_view);
                    Button RetryBtn = dialog.findViewById(R.id.btnDialog);
                    lottieAnimationView.playAnimation();
                    RetryBtn.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(SplashScreen.this)) {
                                callApi();
                                dialog.dismiss();
                            }
                        }
                    });
                    dialog.setCanceledOnTouchOutside(false);
                    dialog.setCancelable(false);
                    dialog.show();
                }*/
            }

        }
    }

    private void callApi() {
        ApiInterface apiInterface = RetrofitClient.getClient().create(ApiInterface.class);
        String AccessToken = prefManager.getAccessToken();
        Call<NetworkResponse> call = apiInterface.getNetwork("Bearer " + AccessToken);
        call.enqueue(new Callback<NetworkResponse>() {
            @Override
            public void onResponse(@NonNull Call<NetworkResponse> call, @NonNull Response<NetworkResponse> response) {
                try {
                    if (response.code() == 200) {
                        NetworkResponse networkResponse = response.body();
                        assert networkResponse != null;
                        if (networkResponse.getResult() != null) {
                            for (int i = 0; i < networkResponse.getResult().getNetworkId().size(); i++) {
                                String Group1 = "";
                                if (networkResponse.getResult().getNetworkId().get(i).getGroup1() != null) {
                                    Group1 = networkResponse.getResult().getNetworkId().get(i).getGroup1();
                                } else {
                                    Group1 = "None";
                                }
                                String Group2 = "";
                                if (networkResponse.getResult().getNetworkId().get(i).getGroup2() != null) {
                                    Group2 = networkResponse.getResult().getNetworkId().get(i).getGroup2();
                                } else {
                                    Group2 = "None";
                                }
                                String Group3 = "";
                                if (networkResponse.getResult().getNetworkId().get(i).getGroup3() != null) {
                                    Group3 = networkResponse.getResult().getNetworkId().get(i).getGroup3();
                                } else {
                                    Group3 = "None";
                                }

                                String NetworkId = "";
                                if (networkResponse.getResult().getNetworkId().get(i).getNetworkId() != null) {
                                    NetworkId = networkResponse.getResult().getNetworkId().get(i).getNetworkId();
                                    networkIdList.add(networkResponse.getResult().getNetworkId().get(i).getNetworkId());
                                } else {
                                    NetworkId = "None";
                                }

                                NetworkListResponse model = new NetworkListResponse(NetworkId, Group1, Group2, Group3);
                                NetworkDBAdaptor.getInstance(SplashScreen.this).insertNetwork(model);

                            }
                            startActivity(new Intent(SplashScreen.this, TreeActivity.class));
                            finish();
                        }
                    } else if (response.code() == 401) {
                        prefManager.setIsUserLogin(false);
                        startActivity(new Intent(SplashScreen.this, LoginActivity.class));
                        finish();
                    } else {
                        Snackbar snack = Snackbar.make(findViewById(android.R.id.content), response.code(), Snackbar.LENGTH_INDEFINITE);
                        snack.show();
                    }
                } catch (Exception e) {
                    e.getLocalizedMessage();
                }
            }

            @Override
            public void onFailure(@NonNull Call<NetworkResponse> call, @NonNull Throwable t) {
                Snackbar snack = Snackbar.make(findViewById(android.R.id.content), "Request Time Out!", Snackbar.LENGTH_INDEFINITE);
                snack.show();
            }
        });
    }

    private void showSettingsDialog() {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(SplashScreen.this);
        builder.setTitle("Need Permissions");

        builder.setMessage("This app needs permission to use this feature. You can grant them in app settings.");
        builder.setPositiveButton("GOTO SETTINGS", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

                dialog.cancel();

                Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                Uri uri = Uri.fromParts("package", getPackageName(), null);
                intent.setData(uri);
                startActivityForResult(intent, 101);
            }
        });
        builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

                dialog.cancel();
            }
        });

        builder.show();
    }

}