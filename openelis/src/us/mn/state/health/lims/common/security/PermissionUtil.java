/*
* The contents of this file are subject to the Mozilla Public License
* Version 1.1 (the "License"); you may not use this file except in
* compliance with the License. You may obtain a copy of the License at
* http://www.mozilla.org/MPL/
*
* Software distributed under the License is distributed on an "AS IS"
* basis, WITHOUT WARRANTY OF ANY KIND, either express or implied. See the
* License for the specific language governing rights and limitations under
* the License.
*
* The Original Code is OpenELIS code.
*
* Copyright (C) The Minnesota Department of Health.  All Rights Reserved.
*/

package us.mn.state.health.lims.common.security;

import java.util.HashSet;

import javax.servlet.http.HttpServletRequest;

import us.mn.state.health.lims.common.action.IActionConstants;
import us.mn.state.health.lims.common.util.SystemConfiguration;
import us.mn.state.health.lims.login.dao.UserModuleDAO;
import us.mn.state.health.lims.login.daoimpl.UserModuleDAOImpl;

public final class PermissionUtil {

	private PermissionUtil() {
	}

	public static boolean hasModule(HttpServletRequest request, String module) {
		return hasAnyModule(request, new String[] { module });
	}

	@SuppressWarnings("unchecked")
	public static boolean hasAnyModule(HttpServletRequest request, String[] modules) {
		if (modules == null || modules.length == 0) {
			return true;
		}

		UserModuleDAO userModuleDAO = new UserModuleDAOImpl();
		if (userModuleDAO.isUserAdmin(request)) {
			return true;
		}

		if ("ROLE".equals(SystemConfiguration.getInstance().getPermissionAgent())) {
			HashSet<String> accessMap = (HashSet<String>) request.getSession()
					.getAttribute(IActionConstants.PERMITTED_ACTIONS_MAP);
			if (accessMap == null) {
				return false;
			}
			for (String module : modules) {
				if (accessMap.contains(module)) {
					return true;
				}
			}
			return false;
		}

		return true;
	}
}
