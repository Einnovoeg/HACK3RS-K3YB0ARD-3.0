/*
 * Copyright (C) 2008 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.pocketworkstation.pckeyboard;

import androidx.fragment.app.Fragment;
import androidx.preference.Preference;

/** Theme, background art, background animation and lighting. */
public class PrefScreenView extends BasePreferenceActivity {

    @Override
    protected Fragment createPreferenceFragment() {
        return new ViewFragment();
    }

    public static class ViewFragment extends PrefScreenActions.BackupAwareFragment {
        @Override
        protected int getPreferencesResource() {
            return R.xml.prefs_view;
        }

        @Override
        public void onResume() {
            super.onResume();
            Preference preference = findPreference(BackgroundImages.PREF);
            if (preference == null || !isAdded()) return;
            int selected = BackgroundImages.selected(requireContext());
            String[] names = getResources().getStringArray(R.array.background_image_entries);
            if (selected > 0 && selected < names.length) {
                preference.setSummary(getString(
                        R.string.summary_background_image_selected, names[selected]));
            } else {
                preference.setSummary(R.string.summary_background_image_none);
            }
        }
    }
}
