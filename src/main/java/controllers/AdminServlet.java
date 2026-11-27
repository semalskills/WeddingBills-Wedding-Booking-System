package controllers;

import dao.AdminDAO;
import dao.ClientDAO;
import dao.VendorDAO;
import models.Admin;
import models.Client;
import models.Vendor;

import javax.servlet.ServletException;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

/**
 * AdminServlet - handles all admin-related HTTP requests.
 */
public class AdminServlet extends HttpServlet {
    private final AdminDAO adminDAO = new AdminDAO();
    private final ClientDAO clientDAO = new ClientDAO();
    private final VendorDAO vendorDAO = new VendorDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null) action = "login";

        switch (action) {
            case "login":
                req.getRequestDispatcher("/admin_login.jsp").forward(req, res);
                break;

            case "dashboard":
                if (!isAdminLoggedIn(req)) { res.sendRedirect("admin?action=login"); return; }
                List<Client> clients = clientDAO.getAllClients();
                List<Vendor> vendors = vendorDAO.getAllVendors();
                List<Admin> admins = adminDAO.getAllAdmins();
                req.setAttribute("clients", clients);
                req.setAttribute("vendors", vendors);
                req.setAttribute("admins", admins);
                req.setAttribute("totalClients", clients.size());
                req.setAttribute("totalVendors", vendors.size());
                req.getRequestDispatcher("/admin_dashboard.jsp").forward(req, res);
                break;

            case "suspendVendor":
                if (!isAdminLoggedIn(req)) { res.sendRedirect("admin?action=login"); return; }
                String vendorId = req.getParameter("id");
                Vendor v = vendorDAO.getVendorById(vendorId);
                if (v != null) { v.setStatus("Suspended"); vendorDAO.updateVendor(v); }
                res.sendRedirect("admin?action=dashboard");
                break;

            case "activateVendor":
                if (!isAdminLoggedIn(req)) { res.sendRedirect("admin?action=login"); return; }
                String vid = req.getParameter("id");
                Vendor av = vendorDAO.getVendorById(vid);
                if (av != null) { av.setStatus("Active"); vendorDAO.updateVendor(av); }
                res.sendRedirect("admin?action=dashboard");
                break;

            case "deleteClient":
                if (!isAdminLoggedIn(req)) { res.sendRedirect("admin?action=login"); return; }
                clientDAO.deleteClient(req.getParameter("id"));
                res.sendRedirect("admin?action=dashboard");
                break;

            case "logout":
                req.getSession().invalidate();
                res.sendRedirect("index.jsp");
                break;

            default:
                res.sendRedirect("admin?action=login");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws IOException, ServletException {
        String action = req.getParameter("action");
        if ("login".equals(action)) {
            String email = req.getParameter("email");
            String password = req.getParameter("password");
            Admin admin = adminDAO.validateLogin(email, password);
            if (admin != null) {
                req.getSession().setAttribute("loggedInAdminId", admin.getId());
                res.sendRedirect("admin?action=dashboard");
            } else {
                req.setAttribute("error", "Invalid admin credentials.");
                req.getRequestDispatcher("/admin_login.jsp").forward(req, res);
            }
        } else if ("addAdmin".equals(action)) {
            if (!isAdminLoggedIn(req)) { res.sendRedirect("admin?action=login"); return; }
            Admin newAdmin = new Admin(UUID.randomUUID().toString(),
                    req.getParameter("email"), req.getParameter("password"),
                    req.getParameter("fullName"), req.getParameter("phone"),
                    req.getParameter("adminLevel"));
            adminDAO.addAdmin(newAdmin);
            res.sendRedirect("admin?action=dashboard");
        }
    }

    private boolean isAdminLoggedIn(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session != null && session.getAttribute("loggedInAdminId") != null;
    }
}
