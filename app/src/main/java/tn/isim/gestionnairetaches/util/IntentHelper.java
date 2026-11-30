package tn.isim.gestionnairetaches.util;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

import tn.isim.gestionnairetaches.R;

/** Intents implicites protégés : pas de plantage si aucune application n'est disponible. */
public final class IntentHelper {
    private IntentHelper() { }

    public static void shareText(Context ctx, String subject, String text) {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_SUBJECT, subject);
        intent.putExtra(Intent.EXTRA_TEXT, text);
        try {
            ctx.startActivity(Intent.createChooser(intent, ctx.getString(R.string.share_chooser)));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(ctx, R.string.no_share_app, Toast.LENGTH_LONG).show();
        }
    }

    /** Ouvre une pièce jointe avec une application du téléphone. */
    public static void openFile(Context ctx, Uri uri, String mime) {
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(uri, mime == null ? "*/*" : mime);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            ctx.startActivity(intent);
        } catch (ActivityNotFoundException | SecurityException e) {
            Toast.makeText(ctx, R.string.no_open_app, Toast.LENGTH_LONG).show();
        }
    }

    public static void sendEmail(Context ctx, String subject, String body) {
        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("mailto:"));
        intent.putExtra(Intent.EXTRA_SUBJECT, subject);
        intent.putExtra(Intent.EXTRA_TEXT, body);
        try {
            ctx.startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(ctx, R.string.no_email_app, Toast.LENGTH_LONG).show();
        }
    }
}
