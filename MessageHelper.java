package com.example.maskan;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.app.Dialog;
import android.content.Context;
import android.os.CountDownTimer;
import android.os.Handler;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.cardview.widget.CardView;

import com.airbnb.lottie.LottieAnimationView;

public class MessageHelper {

    private Context context;
    private static MessageHelper instance;

    // أنواع الرسائل
    public static final int TYPE_SUCCESS = 1;
    public static final int TYPE_ERROR = 2;
    public static final int TYPE_WARNING = 3;
    public static final int TYPE_INFO = 4;
    public static final int TYPE_SAVE = 5;
    public static final int TYPE_DELETE = 6;
    public static final int TYPE_LOADING = 7;

    // Singleton pattern
    public static MessageHelper getInstance(Context context) {
        if (instance == null) {
            instance = new MessageHelper(context);
        }
        return instance;
    }

    private MessageHelper(Context context) {
        this.context = context.getApplicationContext();
    }

    // ==================== 📱 الطريقة الرئيسية ====================

    /**
     * عرض رسالة dialog
     * @param title عنوان الرسالة
     * @param message نص الرسالة
     * @param type نوع الرسالة (استخدم الثوابت: TYPE_SUCCESS, TYPE_ERROR, إلخ)
     * @param autoClose هل تغلق تلقائياً بعد 3 ثواني؟
     */
    public void showDialog(String title, String message, int type, boolean autoClose) {
        showCustomDialog(title, message, type, autoClose, null);
    }

    /**
     * عرض رسالة dialog مع زر إجراء
     * @param title عنوان الرسالة
     * @param message نص الرسالة
     * @param type نوع الرسالة
     * @param buttonText نص زر الإجراء
     * @param buttonClickListener مستمع للنقر على الزر
     */
    public void showDialog(String title, String message, int type,
                           String buttonText, View.OnClickListener buttonClickListener) {
        showCustomDialog(title, message, type, false, buttonText, buttonClickListener);
    }

    // ==================== 🎨 الدالة الأساسية ====================

    private void showCustomDialog(String title, String message, int type,
                                  boolean autoClose, String buttonText,
                                  View.OnClickListener buttonClickListener) {
        // إنشاء الـ Dialog
        final Dialog dialog = new Dialog(context, R.style.DialogTheme);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.custom_message_dialog);

        // إعدادات الـ Window
        Window window = dialog.getWindow();
        if (window != null) {
            window.setLayout(WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.MATCH_PARENT);
            window.setBackgroundDrawableResource(android.R.color.transparent);
            window.setWindowAnimations(R.style.DialogAnimation);
        }

        // الحصول على العناصر
        CardView cardDialog = dialog.findViewById(R.id.cardDialog);
        LottieAnimationView lottieAnimation = dialog.findViewById(R.id.lottieAnimation);
        ImageView ivIcon = dialog.findViewById(R.id.ivIcon);
        TextView tvTitle = dialog.findViewById(R.id.tvTitle);
        TextView tvMessage = dialog.findViewById(R.id.tvMessage);
        ProgressBar progressBar = dialog.findViewById(R.id.progressBar);
        Button btnAction = dialog.findViewById(R.id.btnAction);
        Button btnCancel = dialog.findViewById(R.id.btnCancel);

        // إخفاء العناصر غير المستخدمة
        lottieAnimation.setVisibility(View.GONE);
        ivIcon.setVisibility(View.GONE);
        progressBar.setVisibility(autoClose ? View.VISIBLE : View.GONE);
        btnCancel.setVisibility(buttonClickListener != null ? View.VISIBLE : View.GONE);

        // تعيين البيانات حسب النوع
        setupDialogByType(type, title, message, lottieAnimation, ivIcon, cardDialog);

        // تعيين النصوص
        tvTitle.setText(title);
        tvMessage.setText(message);

        if (buttonText != null) {
            btnAction.setText(buttonText);
        } else {
            btnAction.setText("حسناً");
        }

        // إعداد الزر الرئيسي
        btnAction.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                animateButtonClick(v, new Runnable() {
                    @Override
                    public void run() {
                        if (buttonClickListener != null) {
                            buttonClickListener.onClick(v);
                        }
                        dismissDialogWithAnimation(dialog);
                    }
                });
            }
        });

        // إعداد زر الإلغاء
        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                animateButtonClick(v, new Runnable() {
                    @Override
                    public void run() {
                        dialog.dismiss();
                    }
                });
            }
        });

        // إغلاق تلقائي
        if (autoClose) {
            startAutoCloseTimer(dialog, progressBar);
        }

        // عرض الـ Dialog مع أنيميشن
        showDialogWithAnimation(dialog, cardDialog);
    }

    // النسخة المبسطة (بدون زر إجراء)
    private void showCustomDialog(String title, String message, int type,
                                  boolean autoClose, View.OnClickListener buttonClickListener) {
        showCustomDialog(title, message, type, autoClose, null, buttonClickListener);
    }

    // ==================== ⚙️ دوال المساعدة ====================

    private void setupDialogByType(int type, String title, String message,
                                   LottieAnimationView lottie, ImageView icon, CardView card) {
        switch (type) {
            case TYPE_SUCCESS:
            case TYPE_SAVE:
                lottie.setVisibility(View.VISIBLE);
                lottie.setAnimation(R.raw.success_animation);
                lottie.playAnimation();
                card.setCardBackgroundColor(context.getColor(R.color.success_color));
                break;

            case TYPE_ERROR:
                lottie.setVisibility(View.VISIBLE);
                lottie.setAnimation(R.raw.error_animation);
                lottie.playAnimation();
                card.setCardBackgroundColor(context.getColor(R.color.error_color));
                break;

            case TYPE_WARNING:
                icon.setVisibility(View.VISIBLE);
                icon.setImageResource(R.drawable.ic_warning);
                card.setCardBackgroundColor(context.getColor(R.color.warning_color));
                break;

            case TYPE_INFO:
                icon.setVisibility(View.VISIBLE);
                icon.setImageResource(R.drawable.ic_info);
                card.setCardBackgroundColor(context.getColor(R.color.info_color));
                break;

            case TYPE_DELETE:
                lottie.setVisibility(View.VISIBLE);
                lottie.setAnimation(R.raw.delete_animation);
                lottie.playAnimation();
                card.setCardBackgroundColor(context.getColor(R.color.delete_color));
                break;

            case TYPE_LOADING:
                // سنتعامل معها بشكل خاص
                break;
        }
    }

    private void showDialogWithAnimation(final Dialog dialog, CardView cardDialog) {
        cardDialog.setScaleX(0.8f);
        cardDialog.setScaleY(0.8f);
        cardDialog.setAlpha(0f);

        cardDialog.animate()
                .scaleX(1f)
                .scaleY(1f)
                .alpha(1f)
                .setDuration(400)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .start();

        dialog.show();
    }

    private void dismissDialogWithAnimation(final Dialog dialog) {
        CardView cardDialog = dialog.findViewById(R.id.cardDialog);

        cardDialog.animate()
                .scaleX(0.8f)
                .scaleY(0.8f)
                .alpha(0f)
                .setDuration(300)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        dialog.dismiss();
                    }
                })
                .start();
    }

    private void animateButtonClick(View button, final Runnable action) {
        button.animate()
                .scaleX(0.95f)
                .scaleY(0.95f)
                .setDuration(100)
                .withEndAction(new Runnable() {
                    @Override
                    public void run() {
                        button.animate()
                                .scaleX(1f)
                                .scaleY(1f)
                                .setDuration(100)
                                .withEndAction(action)
                                .start();
                    }
                })
                .start();
    }

    private void startAutoCloseTimer(final Dialog dialog, ProgressBar progressBar) {
        final CountDownTimer timer = new CountDownTimer(3000, 30) {
            @Override
            public void onTick(long millisUntilFinished) {
                int progress = (int) ((3000 - millisUntilFinished) / 30);
                progressBar.setProgress(progress);
            }

            @Override
            public void onFinish() {
                dismissDialogWithAnimation(dialog);
            }
        }.start();

        // إلغاء المؤقت عند إغلاق الـ Dialog
        dialog.setOnDismissListener(dialogInterface -> timer.cancel());
    }

    // ==================== 📝 دوال مختصرة للاستخدام السريع ====================

    public void showSuccess(String message) {
        showDialog("نجاح", message, TYPE_SUCCESS, true);
    }

    public void showError(String message) {
        showDialog("خطأ", message, TYPE_ERROR, false);
    }

    public void showWarning(String message) {
        showDialog("تحذير", message, TYPE_WARNING, true);
    }

    public void showInfo(String message) {
        showDialog("معلومة", message, TYPE_INFO, true);
    }

    public void showSaveSuccess() {
        showDialog("تم الحفظ", "تم حفظ البيانات بنجاح ✅", TYPE_SAVE, true);
    }

    public void showDeleteConfirm(String message, View.OnClickListener onConfirm) {
        showDialog("تأكيد الحذف", message, TYPE_DELETE,
                "نعم، احذف", onConfirm);
    }

    // ==================== 🍞 Toast Messages ====================

    public void showToast(String message, int type) {
        LayoutInflater inflater = LayoutInflater.from(context);
        View layout = inflater.inflate(R.layout.custom_toast, null);

        CardView toastCard = layout.findViewById(R.id.toastCard);
        ImageView ivIcon = layout.findViewById(R.id.ivIcon);
        TextView tvMessage = layout.findViewById(R.id.tvMessage);

        tvMessage.setText(message);

        // تلوين حسب النوع
        int color = getColorByType(type);
        toastCard.setCardBackgroundColor(color);

        Toast toast = new Toast(context);
        toast.setDuration(Toast.LENGTH_LONG);
        toast.setGravity(Gravity.TOP | Gravity.CENTER_HORIZONTAL, 0, 100);
        toast.setView(layout);

        // أنيميشن
        toastCard.setAlpha(0f);
        toastCard.setTranslationY(-100f);

        toastCard.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(500)
                .setInterpolator(new OvershootInterpolator())
                .start();

        toast.show();

        // إغلاق تلقائي مع أنيميشن
        new Handler().postDelayed(() -> {
            toastCard.animate()
                    .alpha(0f)
                    .translationY(-100f)
                    .setDuration(300)
                    .withEndAction(toast::cancel)
                    .start();
        }, 3000);
    }

    private int getColorByType(int type) {
        switch (type) {
            case TYPE_SUCCESS: return context.getColor(R.color.success_color);
            case TYPE_ERROR: return context.getColor(R.color.error_color);
            case TYPE_WARNING: return context.getColor(R.color.warning_color);
            case TYPE_INFO: return context.getColor(R.color.info_color);
            default: return context.getColor(R.color.success_color);
        }
    }

    // ==================== ⏳ رسائل التحميل ====================

    private Dialog loadingDialog;

    public void showLoading(String message) {
        if (loadingDialog != null && loadingDialog.isShowing()) {
            loadingDialog.dismiss();
        }

        loadingDialog = new Dialog(context, R.style.DialogTheme);
        loadingDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        loadingDialog.setContentView(R.layout.custom_loading_dialog);
        loadingDialog.setCancelable(false);

        Window window = loadingDialog.getWindow();
        if (window != null) {
            window.setLayout(WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.MATCH_PARENT);
            window.setBackgroundDrawableResource(android.R.color.transparent);
        }

        LottieAnimationView lottieLoading = loadingDialog.findViewById(R.id.lottieLoading);
        TextView tvLoadingMessage = loadingDialog.findViewById(R.id.tvLoadingMessage);

        lottieLoading.setAnimation(R.raw.loading_animation);
        lottieLoading.playAnimation();
        tvLoadingMessage.setText(message);

        loadingDialog.show();
    }

    public void hideLoading() {
        if (loadingDialog != null && loadingDialog.isShowing()) {
            loadingDialog.dismiss();
        }
        loadingDialog = null;
    }
}