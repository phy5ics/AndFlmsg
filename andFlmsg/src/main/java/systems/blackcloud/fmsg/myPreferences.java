/*
 * Preferences.java
 *
 * Copyright (C) 2011 John Douyere (VK2ETA)
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

package systems.blackcloud.fmsg;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.CheckBoxPreference;
import android.preference.ListPreference;
import android.preference.Preference;
import android.preference.PreferenceActivity;
import android.preference.PreferenceCategory;
import android.preference.PreferenceManager;

public class myPreferences extends PreferenceActivity {

    private String appliedScheme = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        if (AndFlmsg.mysp == null) {
            AndFlmsg.mysp = PreferenceManager.getDefaultSharedPreferences(this);
        }
        appliedScheme = FmsgTheme.applyPrefsTheme(this);
        super.onCreate(savedInstanceState);

        addPreferencesFromResource(R.xml.preferences);

        final ListPreference themePref = (ListPreference) findPreference(FmsgTheme.PREF_KEY);
        if (themePref != null) {
            String current = FmsgTheme.getCurrentScheme(this);
            themePref.setValue(current);
            themePref.setSummary(FmsgTheme.getSchemeDescription(current));
            themePref.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() {
                @Override
                public boolean onPreferenceChange(Preference preference, Object newValue) {
                    String nextScheme = FmsgTheme.normalizeScheme(String.valueOf(newValue));
                    FmsgTheme.setScheme(myPreferences.this, nextScheme);
                    preference.setSummary(FmsgTheme.getSchemeDescription(nextScheme));
                    if (!nextScheme.equals(appliedScheme)) {
                        recreate();
                    }
                    return true;
                }
            });
        }

        // Dynamic mode list preferences
        PreferenceCategory targetCategory = (PreferenceCategory) findPreference("listofmodestouse");
        if (targetCategory != null && Modem.modemCapListString != null) {
            for (int i = 0; i < Modem.numModes; i++) {
                CheckBoxPreference checkBoxPreference = new CheckBoxPreference(this);
                checkBoxPreference.setKey("USE" + Modem.modemCapListString[i]);
                checkBoxPreference.setTitle("Use " + Modem.modemCapListString[i]);
                targetCategory.addPreference(checkBoxPreference);
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        AndFlmsg.splistener = new SharedPreferences.OnSharedPreferenceChangeListener() {
            public void onSharedPreferenceChanged(SharedPreferences prefs, String key) {
                if (key == null) return;
                if (key.equals("AFREQUENCY") || key.equals("SLOWCPU") ||
                        key.startsWith("USE") || key.equals("RSID_ERRORS") ||
                        key.equals("RSIDWIDESEARCH")) {
                    AndFlmsg.RXParamsChanged = true;
                }
            }
        };

        if (AndFlmsg.mysp != null && AndFlmsg.splistener != null) {
            AndFlmsg.mysp.registerOnSharedPreferenceChangeListener(AndFlmsg.splistener);
        }
    }
}
