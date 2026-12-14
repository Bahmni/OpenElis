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

package us.mn.state.health.lims.common.servlet.query;
        
import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import us.mn.state.health.lims.common.action.IActionConstants;
import us.mn.state.health.lims.common.exception.LIMSRuntimeException;
import us.mn.state.health.lims.common.provider.query.BaseQueryProvider;
import us.mn.state.health.lims.common.provider.query.QueryProviderFactory;
import us.mn.state.health.lims.common.provider.validation.BaseValidationProvider;
import us.mn.state.health.lims.common.provider.validation.ValidationProviderFactory;
import us.mn.state.health.lims.common.security.PermissionUtil;
import us.mn.state.health.lims.common.servlet.validation.AjaxServlet;
import us.mn.state.health.lims.common.util.StringUtil;

public class AjaxQueryXMLServlet extends AjaxServlet {

	/**
	 * 
	 */
	private static final long serialVersionUID = -7346331231442794642L;

	public void sendData(String field, String message,
			HttpServletRequest request, HttpServletResponse response)
			throws IOException, ServletException {

        response.setCharacterEncoding("utf-8");
        
		if (!StringUtil.isNullorNill(field)) {
			response.setContentType("text/xml");
			response.setHeader("Cache-Control", "no-cache");
			response.getWriter().write("<fieldmessage>");
			response.getWriter().write("<formfield>" + field + "</formfield>");
			response.getWriter().write("<message>" + message + "</message>");
			response.getWriter().write("</fieldmessage>");
		} else {
			response.setStatus(HttpServletResponse.SC_NO_CONTENT);
		}
	}

	public void doGet(HttpServletRequest request, HttpServletResponse response)
			throws IOException, ServletException, LIMSRuntimeException {

		HttpSession session = request.getSession(false);
		if (session == null
				|| session.getAttribute(IActionConstants.USER_SESSION_DATA) == null) {
			response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
			return;
		}

		String queryProvider = request.getParameter("provider");
		BaseQueryProvider provider = (BaseQueryProvider) QueryProviderFactory
				.getInstance().getQueryProvider(queryProvider);
		provider.setServlet(this);

		if (!isAuthorized(request, provider)) {
			response.sendError(HttpServletResponse.SC_FORBIDDEN);
			return;
		}

		provider.processRequest(request, response);
	}

	private boolean isAuthorized(HttpServletRequest request, BaseQueryProvider provider) {
		return PermissionUtil.hasAnyModule(request, provider.getRequiredModules());
	}

}
