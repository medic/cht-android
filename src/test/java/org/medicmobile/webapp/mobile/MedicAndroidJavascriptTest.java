package org.medicmobile.webapp.mobile;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assume.assumeTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.app.ActivityManager;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;

import org.json.JSONObject;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnit;
import org.mockito.junit.MockitoRule;
import org.mockito.quality.Strictness;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.io.File;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class MedicAndroidJavascriptTest {
	@Rule
	public MockitoRule rule = MockitoJUnit.rule().strictness(Strictness.STRICT_STUBS);

	@Mock
	private EmbeddedBrowserActivity parentMock;
	@Mock
	private PackageManager packageManagerMock;
	@Mock
	private ActivityManager activityManagerMock;
	@Mock
	private ConnectivityManager connectivityManagerMock;
	@Mock
	private Network networkMock;
	@Mock
	private NetworkInfo networkInfoMock;

	private MedicAndroidJavascript medicAndroidJavascript;

	@Before
	public void setup() throws Exception {
		// getDeviceInfo() reads /proc/cpuinfo from the host JVM, which only exists on Linux
		assumeTrue(new File("/proc/cpuinfo").canRead());

		PackageInfo packageInfo = new PackageInfo();
		packageInfo.packageName = "org.medicmobile.webapp.mobile";
		packageInfo.versionName = "1.0.0";
		when(parentMock.getPackageName()).thenReturn(packageInfo.packageName);
		when(parentMock.getPackageManager()).thenReturn(packageManagerMock);
		when(packageManagerMock.getPackageInfo(packageInfo.packageName, 0)).thenReturn(packageInfo);

		when(connectivityManagerMock.getActiveNetworkInfo()).thenReturn(networkInfoMock);
		when(connectivityManagerMock.getActiveNetwork()).thenReturn(networkMock);

		medicAndroidJavascript = new MedicAndroidJavascript(parentMock);
		medicAndroidJavascript.setActivityManager(activityManagerMock);
		medicAndroidJavascript.setConnectivityManager(connectivityManagerMock);
	}

	@Test
	public void getDeviceInfo_withNullNetworkCapabilities_returnsEmptyNetwork() throws Exception {
		when(connectivityManagerMock.getNetworkCapabilities(networkMock)).thenReturn(null);

		JSONObject deviceInfo = new JSONObject(medicAndroidJavascript.getDeviceInfo());

		assertFalse(deviceInfo.has("error"));
		assertTrue(deviceInfo.has("app"));
		assertTrue(deviceInfo.has("software"));
		assertTrue(deviceInfo.has("hardware"));
		assertTrue(deviceInfo.has("storage"));
		assertTrue(deviceInfo.has("ram"));
		assertEquals(0, deviceInfo.getJSONObject("network").length());
	}

	@Test
	public void getDeviceInfo_withNetworkCapabilities_returnsBandwidth() throws Exception {
		NetworkCapabilities networkCapabilities = mock(NetworkCapabilities.class);
		when(networkCapabilities.getLinkDownstreamBandwidthKbps()).thenReturn(1000);
		when(networkCapabilities.getLinkUpstreamBandwidthKbps()).thenReturn(500);
		when(connectivityManagerMock.getNetworkCapabilities(networkMock)).thenReturn(networkCapabilities);

		JSONObject network = new JSONObject(medicAndroidJavascript.getDeviceInfo()).getJSONObject("network");

		assertEquals(1000, network.getInt("downSpeed"));
		assertEquals(500, network.getInt("upSpeed"));
	}
}
