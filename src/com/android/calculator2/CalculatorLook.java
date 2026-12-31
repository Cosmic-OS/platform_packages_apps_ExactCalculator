/*
 * SPDX-FileCopyrightText: Cosmic-OS
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.calculator2;

import android.app.Activity;
import android.app.Application;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;

import app.cosmic.glass.GlassKind;
import app.cosmic.pages.AppLook;
import app.cosmic.pages.CosmicPages;
import app.cosmic.pages.Dresser;
import app.cosmic.pages.PageBook;

import com.google.android.material.button.MaterialButton;

/** The calculator in the theme of the phone: a glass display above keys of glass. */
final class CalculatorLook implements PageBook {

    private static final float DISPLAY = 32;
    private static final float KEY = 60;

    private CalculatorLook() {}

    static void install(Application app) {
        CosmicPages.install(app, new CalculatorLook());
    }

    @Override
    public boolean dress(@NonNull Activity activity, @Nullable Fragment fragment,
            @NonNull View view, @NonNull Dresser dresser) {
        if (!(activity instanceof Calculator) || fragment instanceof DialogFragment) {
            return false;
        }
        if (fragment != null) {
            return true;
        }

        activity.findViewById(R.id.main_calculator).setBackground(null);
        AppLook.glass(dresser, activity.findViewById(R.id.display), DISPLAY);
        AppLook.glass(dresser, activity.findViewById(R.id.history_frame), DISPLAY);
        for (int pad : new int[] {R.id.advanced_pad, R.id.input_pad}) {
            final ViewGroup keys = activity.findViewById(pad);
            keys.setBackground(null);
            for (int i = 0; i < keys.getChildCount(); i++) {
                if (keys.getChildAt(i) instanceof MaterialButton) {
                    key((MaterialButton) keys.getChildAt(i), pad == R.id.advanced_pad, dresser);
                }
            }
        }
        return true;
    }

    private static void key(MaterialButton key, boolean isAdvanced, Dresser dresser) {
        final int id = key.getId();
        final boolean isEquals = id == R.id.eq;
        final boolean isDigit = Character.isDigit(digitOf(key)) || id == R.id.dec_point
                || id == R.id.del;
        key.setBackgroundTintList(null);
        key.setStateListAnimator(null);
        if (isAdvanced) {
            // These are many and small, so they stand on the sky without glass.
            AppLook.wear(dresser, key, () -> {
                key.setBackgroundColor(Color.TRANSPARENT);
                key.setTextColor(AppLook.choices(AppLook.accent(dresser), AppLook.ink(dresser)));
            });
            return;
        }
        AppLook.glass(dresser, key, KEY, isEquals ? GlassKind.CHOSEN
                : isDigit ? GlassKind.CARD : GlassKind.CHIP);
        AppLook.wear(dresser, key, () -> {
            final int ink = isEquals ? AppLook.onAccent(dresser)
                    : isDigit ? AppLook.cardInk(key) : AppLook.cardAccent(dresser, key);
            key.setTypeface(AppLook.typeface(dresser, key));
            key.setTextColor(ink);
            key.setIconTint(ColorStateList.valueOf(ink));
        });
    }

    private static char digitOf(TextView key) {
        return key.getText().length() == 1 ? key.getText().charAt(0) : ' ';
    }
}
