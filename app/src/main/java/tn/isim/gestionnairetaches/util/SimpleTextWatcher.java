package tn.isim.gestionnairetaches.util;

import android.text.TextWatcher;

/** Il suffit de redéfinir afterTextChanged(). */
public abstract class SimpleTextWatcher implements TextWatcher {
    @Override
    public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

    @Override
    public void onTextChanged(CharSequence s, int start, int before, int count) { }
}
