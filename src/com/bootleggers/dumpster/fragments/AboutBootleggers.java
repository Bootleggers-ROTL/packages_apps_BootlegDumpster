/*
 *  Copyright (C) 2016 The Dirty Unicorns Project
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 2 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 *
 */

package com.bootleggers.dumpster.fragments;

import android.content.ContentResolver;
import android.content.res.Resources;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.SystemProperties;
import android.os.UserHandle;
import android.os.Vibrator;
import android.text.TextUtils;
import androidx.preference.PreferenceCategory;
import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceScreen;
import androidx.preference.Preference.OnPreferenceChangeListener;
import androidx.preference.SwitchPreference;
import android.provider.Settings;
import android.text.format.DateFormat;
import android.text.TextUtils;
import android.util.Log;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Random;

import com.android.internal.logging.nano.MetricsProto;
import com.android.settings.R;
import com.android.settings.SettingsPreferenceFragment;
import com.android.settingslib.widget.FooterPreference;

public class AboutBootleggers extends SettingsPreferenceFragment implements
        Preference.OnPreferenceChangeListener{
    
    private static final String BTLG_ROM_SHARE = "bootleg_sharemsg";
    private static final String TAG = "AboutBootleggers";
    private static final String KEY_TESTING_BUILD_ALERT = "footer_alert_testbuild";
    private static final String PROP_BOOTLEGGERS_CODENAME = "ro.bootleggers.device";
    private static final String PROP_BOOTLEGGERS_MAINTAINER = "ro.bootleggers.maintainer";
    private static final String PROP_BOOTLEGGERS_MUSICODENAME = "ro.bootleggers.songcodename";
    private static final String PROP_BOOTLEGGERS_MUSICODENAME_URL = "ro.bootleggers.songcodeurl";
    private static final String PROP_BOOTLEGGERS_RELEASE_TYPE = "ro.bootleggers.releasetype";
    private static final String PROP_BOOTLEGGERS_VERSION = "ro.bootleggers.version";
    private static final String PROP_BOOTLEGGERS_VERSION_SHORT = "ro.bootleggers.build.version";
    private static final Uri INTENT_BOOTLEG_MUSICODE = Uri.parse(
                        SystemProperties.get(PROP_BOOTLEGGERS_MUSICODENAME_URL));
    private static final String INTENT_EXTRA_SHOW_BUILD_INFO = "show_build_extended_info";
    private PreferenceCategory prefCatBootlegInfo;
    private Preference prefROMVersion;
    private Preference prefBuildDate;
    private Preference prefReleaseType;
    private Preference prefDeviceMaintainer;
    private Preference prefMusicalCodename;
    private FooterPreference mFooterPreference;

    @Override
    public void onCreate(Bundle icicle) {
        super.onCreate(icicle);
        final PreferenceScreen prefScreen = getPreferenceScreen();
        Resources res = getResources();
        final Context mContext = getContext();

        addPreferencesFromResource(R.xml.bootleg_dumpster_frag_about);

        // Intent we're going to use for the build info

        /** All main stuff we'll declare to check on build.prop **/
        String bootlegVersion = SystemProperties.get(PROP_BOOTLEGGERS_VERSION, "Unknown");
        String bootlegMaintainer = SystemProperties.get(PROP_BOOTLEGGERS_MAINTAINER, "Aidonnou");
        String bootlegCodename = SystemProperties.get(PROP_BOOTLEGGERS_CODENAME, "dedvice");
        String bootlegShort = SystemProperties.get(PROP_BOOTLEGGERS_VERSION_SHORT, "Bruhleggers");
        String bootlegReleaseType = SystemProperties.get(PROP_BOOTLEGGERS_RELEASE_TYPE, "Unknown");
        String bootlegSongCodename = SystemProperties.get(PROP_BOOTLEGGERS_MUSICODENAME, "no music");
        String bootlegSongCodenameURL = SystemProperties.get(PROP_BOOTLEGGERS_MUSICODENAME_URL, "https://youtu.be/RrESvSRNpeo");

        /** preference listing **/
        prefCatBootlegInfo = (PreferenceCategory) findPreference("pref_bootleg_rominfo");
        prefROMVersion = (Preference) findPreference("bootleg_rom_version_raw");
        prefBuildDate = (Preference) findPreference("bootleg_build_date");
        prefReleaseType = (Preference) findPreference("bootleg_release_type");
        prefDeviceMaintainer = (Preference) findPreference("bootleg_device_maintainer");
        prefMusicalCodename = (Preference) findPreference("bootleg_musical_codename");
        mFooterPreference = (FooterPreference) findPreference(KEY_TESTING_BUILD_ALERT);

        // Before doing all the work, check if there's a intent to show this
        boolean showBuildInfo = false;
        Bundle args = getArguments();
        if (args != null && args.containsKey(INTENT_EXTRA_SHOW_BUILD_INFO)) {
            showBuildInfo = args.getBoolean(INTENT_EXTRA_SHOW_BUILD_INFO, false);
        } else if (getIntent() != null) {
            showBuildInfo = getIntent().getBooleanExtra(INTENT_EXTRA_SHOW_BUILD_INFO, false);
        }

        // Check if maintainer name isn't aidonnou, then it will show it
        boolean hasDeviceMaintainer = !bootlegMaintainer.equals("Aidonnou");
        boolean isBuildOfficial = bootlegReleaseType.equals("Shishufied");
        boolean isBuildTesting = bootlegReleaseType.equals("Testing");
        boolean hasActualMusicode = bootlegSongCodename.contains("niceparse");

        // Whether we can show the category or not, here we go
        prefCatBootlegInfo.setVisible(showBuildInfo);

        if (showBuildInfo) {
            // Add the summaries for the preferences
            // TODO: Remove this hacky approach, in case we change the ZIP name
            prefROMVersion.setSummary("BootleggersROM-" + bootlegVersion);

            // Add the summary for the ROM release type
            String releaseTypeFormatted;
            switch (bootlegReleaseType) {
                case "Shishufied":
                    releaseTypeFormatted = mContext.getString(
                            R.string.bootleggers_releasetype_skeleton, bootlegReleaseType,
                                mContext.getString(R.string.bootleg_type_official));

                case "Unshishufied":
                    releaseTypeFormatted = mContext.getString(
                            R.string.bootleggers_releasetype_skeleton, bootlegReleaseType,
                                mContext.getString(R.string.bootleg_type_unofficial));

                default:
                    String releaseUnknownFormatted = mContext.getString(
                            R.string.bootleg_type_unknown) + " " + mContext.getString(
                            R.string.bootleg_type_unknown_extra);
                    releaseTypeFormatted = mContext.getString(
                            R.string.bootleggers_releasetype_skeleton, bootlegReleaseType,
                                releaseUnknownFormatted);
            }
            prefReleaseType.setSummary(releaseTypeFormatted);

            // Setting the summary for the localized build date with a fallback build date iykyk :^)
            String bootlegDate = "20171125";
            String[] versionParts = bootlegVersion.split("-");
            if (versionParts.length > 1 && !TextUtils.isEmpty(versionParts[1])) {
                try {
                    SimpleDateFormat template = new SimpleDateFormat("yyyyMMdd", Locale.US);
                    Date buildDate = template.parse(versionParts[1]);
                    String format = DateFormat.getBestDateTimePattern(
                            Locale.getDefault(), "dMMMMyyyy");
                    bootlegDate = DateFormat.format(format, buildDate).toString();
                } catch (ParseException e) {
                    // date not parsed for some reason, let's use a fallback
                    bootlegDate = mContext.getString(R.string.unknown);
                }
            }
            prefBuildDate.setSummary(bootlegDate);

            // Special case for the device maintainer pref
            prefDeviceMaintainer.setVisible(isBuildOfficial);
            if (isBuildOfficial) prefDeviceMaintainer.setSummary(String.valueOf(bootlegMaintainer));

            // Sets the summary and the intent of the musical codename
            if (hasActualMusicode) {
                String musicFinal = bootlegSongCodename.substring(bootlegSongCodename.lastIndexOf(".") + 1);
                musicFinal = musicFinal.replace('_',' ');
                final Intent musicCodenameIntent = new Intent();
                musicCodenameIntent.setAction(Intent.ACTION_VIEW);
                musicCodenameIntent.setData(Uri.parse(bootlegSongCodenameURL));
                prefMusicalCodename.setSummary(musicFinal);
                prefMusicalCodename.setIntent(musicCodenameIntent);
            }
            prefMusicalCodename.setVisible(hasActualMusicode);
        }

        // Show a nice footer message about Testing builds
        mFooterPreference.setVisible(isBuildTesting);
    }


    public boolean onPreferenceChange(Preference preference, Object newValue) {
        ContentResolver resolver = getActivity().getContentResolver();

        return false;
    }

    //Code of this taken from RR Share option, thanks to them, they got fully credit of it.

    public boolean onPreferenceTreeClick(Preference preference) {
        
        final PreferenceScreen prefScreen = getPreferenceScreen();


        if (preference.getKey().equals(BTLG_ROM_SHARE)) {
            final int min = 1;
            final int max = 7;
            Random rand = new Random();
            final int msgNumb = rand.nextInt((max - min) + 1) + min;
            Intent intent = new Intent();
            intent.setAction(Intent.ACTION_SEND);
            intent.setType("text/plain");
            if (msgNumb == 1) {
              intent.putExtra(Intent.EXTRA_TEXT, String.format(
              getActivity().getString(R.string.bootleg_sharemsg1)));
            } else if (msgNumb == 2) {
              intent.putExtra(Intent.EXTRA_TEXT, String.format(
              getActivity().getString(R.string.bootleg_sharemsg2)));
            } else if (msgNumb == 3) {
              intent.putExtra(Intent.EXTRA_TEXT, String.format(
              getActivity().getString(R.string.bootleg_sharemsg3)));
            } else if (msgNumb == 4) {
              intent.putExtra(Intent.EXTRA_TEXT, String.format(
              getActivity().getString(R.string.bootleg_sharemsg4)));
            } else if (msgNumb == 5) {
              intent.putExtra(Intent.EXTRA_TEXT, String.format(
              getActivity().getString(R.string.bootleg_sharemsg5)));
            } else if (msgNumb == 6) {
              intent.putExtra(Intent.EXTRA_TEXT, String.format(
              getActivity().getString(R.string.bootleg_sharemsg6)));
            } else if (msgNumb == 7) {
              intent.putExtra(Intent.EXTRA_TEXT, String.format(
              getActivity().getString(R.string.bootleg_sharemsg7)));
            } else {
              intent.putExtra(Intent.EXTRA_TEXT, String.format(
              getActivity().getString(R.string.bootleg_sharemsg6)));
            }

            startActivity(Intent.createChooser(intent, getActivity().getString(R.string.share_chooser_title)));
            } else {
                // If not handled, let preferences handle it.
                return super.onPreferenceTreeClick(preference);
        }
        return true;
    }

    @Override
    public int getMetricsCategory() {
        return MetricsProto.MetricsEvent.BOOTLEG;
    }

}
