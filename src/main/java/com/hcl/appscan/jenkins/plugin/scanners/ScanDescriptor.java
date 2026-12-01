/**
 * @ Copyright IBM Corporation 2016.
 * @ Copyright HCL Technologies Ltd. 2025, 2026.
 * LICENSE: Apache License, Version 2.0 https://www.apache.org/licenses/LICENSE-2.0
 */

package com.hcl.appscan.jenkins.plugin.scanners;

import com.cloudbees.plugins.credentials.CredentialsProvider;
import com.hcl.appscan.jenkins.plugin.Messages;
import com.hcl.appscan.sdk.CoreConstants;
import hudson.model.Descriptor;
import hudson.model.Item;
import hudson.model.ItemGroup;
import hudson.util.FormValidation;
import jenkins.model.Jenkins;
import org.apache.wink.json4j.JSONException;
import org.apache.wink.json4j.JSONObject;

public abstract class ScanDescriptor extends Descriptor<Scanner> {
	public ScanDescriptor() {
	}

	public static boolean hasPermission(Item context) {
		return hasPermissionContext(context);
	}

	public static boolean hasPermission(ItemGroup<?> context) {
		return hasPermissionContext(context);
	}

	private static boolean hasPermissionContext(Object context) {
		if (context == null) {
			return Jenkins.get().hasPermission(Jenkins.ADMINISTER);
		}
		if (context instanceof Item) {
			Item item = (Item) context;
			return item.hasPermission(Item.EXTENDED_READ) || item.hasPermission(CredentialsProvider.USE_ITEM);
		}
		if (context instanceof Jenkins) {
			return ((Jenkins) context).hasPermission(Jenkins.ADMINISTER);
		}
		return false;
	}

    protected FormValidation scanIdValidation(JSONObject scanDetails, String application) throws JSONException {
            if(scanDetails == null) {
                return FormValidation.error(Messages.error_invalid_scan_id_ui());
            } else {
                String status = scanDetails.getJSONObject("LatestExecution").getString("Status");
                if (!(status.equals("Ready") || status.equals("Paused") || status.equals("Failed"))) {
                    return FormValidation.error(Messages.error_scan_id_validation_status(status));
                } else if (!scanDetails.get("RescanAllowed").equals(true) && scanDetails.get("ParsedFromUploadedFile").equals(true)) {
                    return FormValidation.error(Messages.error_invalid_scan_id_rescan_allowed_ui());
                } else if (!scanDetails.get(CoreConstants.APP_ID).equals(application)) {
                    return FormValidation.error(Messages.error_invalid_scan_id_application_ui());
                }
            }
            return FormValidation.ok();
    }
}
