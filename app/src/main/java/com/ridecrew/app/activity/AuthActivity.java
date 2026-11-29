/*
 * Projet       : RideCrew
 * Fichier      : AuthActivity.java
 * Description  : Ecran de connexion et d'inscription : validation des champs puis navigation par Intent.
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.ridecrew.app.R;
import com.ridecrew.app.util.Extras;
import com.ridecrew.app.util.Motion;
import com.ridecrew.app.util.Prefs;

import java.util.regex.Pattern;

/**
 * Premier ecran de l'application. Deux modes dans la meme activite : « Se connecter » et « Créer un compte ».
 * Apres une inscription on enchaine sur les contacts d'urgence, puis le profil, puis les permissions.
 * L'authentification reelle (Firebase) viendra dans une etape ulterieure : ici les champs sont seulement valides.
 */
public class AuthActivity extends BaseActivity {
    private static final String STATE_SIGNUP = "signup_mode";
    private static final Pattern USERNAME = Pattern.compile("^[a-z0-9_]{3,20}$");

    private boolean signupMode;
    private LinearLayout signupFields;
    private View privacyNote;
    private TextView subtitle;
    private TextView error;
    private Button submit;
    private Button switchMode;
    private EditText inputName;
    private EditText inputUsername;
    private EditText inputPhone;
    private EditText inputEmail;
    private EditText inputPassword;

    @Override
    protected int layoutRes() {
        return R.layout.activity_auth;
    }

    @Override
    protected boolean showUpButton() {
        return false;
    }

    @Override
    protected void onReady(@Nullable Bundle savedInstanceState) {
        signupFields = findViewById(R.id.signupFields);
        privacyNote = findViewById(R.id.privacyNote);
        subtitle = findViewById(R.id.authSubtitle);
        error = findViewById(R.id.authError);
        submit = findViewById(R.id.authSubmit);
        switchMode = findViewById(R.id.authSwitch);
        inputName = findViewById(R.id.inputName);
        inputUsername = findViewById(R.id.inputUsername);
        inputPhone = findViewById(R.id.inputPhone);
        inputEmail = findViewById(R.id.inputEmail);
        inputPassword = findViewById(R.id.inputPassword);

        signupMode = savedInstanceState != null && savedInstanceState.getBoolean(STATE_SIGNUP);
        Motion.pop(findViewById(R.id.authLogo));
        applyMode();

        submit.setOnClickListener(v -> submit());
        switchMode.setOnClickListener(v -> {
            Motion.layoutChange((android.view.ViewGroup) findViewById(R.id.authContent));
            signupMode = !signupMode;
            error.setVisibility(View.GONE);
            applyMode();
        });
        inputPassword.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                submit();
                return true;
            }
            return false;
        });
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(STATE_SIGNUP, signupMode);
    }

    private void applyMode() {
        signupFields.setVisibility(signupMode ? View.VISIBLE : View.GONE);
        privacyNote.setVisibility(signupMode ? View.VISIBLE : View.GONE);
        subtitle.setText(signupMode ? R.string.auth_subtitle_signup : R.string.auth_subtitle_login);
        submit.setText(signupMode ? R.string.auth_continue : R.string.auth_login);
        switchMode.setText(signupMode ? R.string.auth_switch_to_login : R.string.auth_switch_to_signup);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(signupMode ? R.string.auth_title_signup : R.string.auth_title_login);
        }
    }

    private void submit() {
        String email = inputEmail.getText().toString().trim();
        String password = inputPassword.getText().toString();
        if (signupMode) {
            String name = inputName.getText().toString().trim();
            String username = inputUsername.getText().toString().trim().toLowerCase();
            String phone = inputPhone.getText().toString().replaceAll("[\\s-]", "");
            if (name.isEmpty()) { showError(R.string.error_name); return; }
            if (!USERNAME.matcher(username).matches()) { showError(R.string.error_username); return; }
            if (!phone.matches("^\\+?[0-9]{8,15}$")) { showError(R.string.error_phone); return; }
            if (!email.contains("@") || !email.contains(".")) { showError(R.string.error_email); return; }
            if (password.length() < 8) { showError(R.string.error_password); return; }
            Prefs.setUserName(this, name);
            Intent intent = new Intent(this, EmergencyContactsActivity.class);
            intent.putExtra(Extras.ONBOARDING, true);
            intent.putExtra(Extras.USER_NAME, name);
            startActivity(intent);
            finish();
        } else {
            if (!email.contains("@")) { showError(R.string.error_email_login); return; }
            if (password.isEmpty()) { showError(R.string.error_password_login); return; }
            Intent intent = new Intent(this, HomeActivity.class);
            intent.putExtra(Extras.USER_NAME, Prefs.userName(this));
            startActivity(intent);
            finish();
        }
    }

    private void showError(int message) {
        error.setText(message);
        error.setVisibility(View.VISIBLE);
    }
}
