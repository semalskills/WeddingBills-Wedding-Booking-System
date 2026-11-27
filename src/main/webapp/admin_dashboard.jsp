<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List, models.Client, models.Vendor, models.Admin" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Admin Dashboard - WeddingBliss</title>
    <script src="https://cdn.tailwindcss.com"></script>
    <link href="https://fonts.googleapis.com/css2?family=Outfit:wght@400;500;600;700;800&display=swap" rel="stylesheet">
    <style>
        body { font-family: 'Outfit', sans-serif; }
        .sidebar { background: linear-gradient(180deg, #1e1b4b 0%, #312e81 100%); }
    </style>
</head>
<body class="bg-gray-50 min-h-screen">
    <%
        List<Client> clients = (List<Client>) request.getAttribute("clients");
        List<Vendor> vendors = (List<Vendor>) request.getAttribute("vendors");
        List<Admin> admins = (List<Admin>) request.getAttribute("admins");
        if (clients == null || vendors == null) { response.sendRedirect("admin?action=login"); return; }
    %>

    <!-- Topbar -->
    <nav class="bg-white border-b border-gray-100 sticky top-0 z-40 shadow-sm">
        <div class="max-w-7xl mx-auto px-6 h-16 flex items-center justify-between">
            <div class="flex items-center gap-3">
                <div class="w-9 h-9 bg-gradient-to-br from-red-500 to-orange-500 rounded-xl flex items-center justify-center text-white font-bold text-sm">A</div>
                <div>
                    <div class="font-bold text-gray-800 text-sm">WeddingBliss Admin</div>
                    <div class="text-xs text-gray-400">Management Dashboard</div>
                </div>
            </div>
            <div class="flex items-center gap-4">
                <a href="booking?action=manage" class="text-gray-600 hover:text-indigo-600 text-sm font-medium transition-colors">Manage Bookings</a>
                <a href="review?action=list" class="text-gray-600 hover:text-indigo-600 text-sm font-medium transition-colors">Reviews</a>
                <a href="admin?action=logout" id="admin-logout-btn"
                   class="px-4 py-2 text-red-500 border border-red-200 hover:bg-red-50 font-medium text-sm rounded-lg transition-colors">Logout</a>
            </div>
        </div>
    </nav>

    <div class="max-w-7xl mx-auto px-6 py-8">
        <!-- Stats Row -->
        <div class="grid grid-cols-2 md:grid-cols-4 gap-4 mb-8">
            <div class="bg-gradient-to-br from-indigo-600 to-purple-600 rounded-2xl p-5 text-white shadow-lg">
                <div class="text-4xl font-black"><%= clients.size() %></div>
                <div class="text-indigo-200 text-sm mt-1">Registered Clients</div>
            </div>
            <div class="bg-gradient-to-br from-emerald-500 to-teal-600 rounded-2xl p-5 text-white shadow-lg">
                <div class="text-4xl font-black"><%= vendors.size() %></div>
                <div class="text-emerald-200 text-sm mt-1">Total Vendors</div>
            </div>
            <div class="bg-gradient-to-br from-amber-500 to-orange-500 rounded-2xl p-5 text-white shadow-lg">
                <div class="text-4xl font-black">
                    <%= vendors.stream().filter(v -> "Active".equals(v.getStatus())).count() %>
                </div>
                <div class="text-amber-200 text-sm mt-1">Active Vendors</div>
            </div>
            <div class="bg-gradient-to-br from-pink-500 to-rose-600 rounded-2xl p-5 text-white shadow-lg">
                <div class="text-4xl font-black">
                    <%= vendors.stream().filter(v -> "Suspended".equals(v.getStatus())).count() %>
                </div>
                <div class="text-pink-200 text-sm mt-1">Suspended</div>
            </div>
        </div>

        <div class="grid lg:grid-cols-2 gap-6">
            <!-- Clients Table -->
            <div class="bg-white rounded-3xl border border-gray-100 shadow-sm overflow-hidden">
                <div class="p-6 border-b border-gray-100 flex items-center justify-between">
                    <h2 class="text-lg font-bold text-gray-900">Registered Clients</h2>
                    <span class="px-3 py-1 bg-indigo-100 text-indigo-700 text-xs font-semibold rounded-full"><%= clients.size() %> total</span>
                </div>
                <div class="overflow-x-auto">
                    <table class="w-full">
                        <thead>
                            <tr class="bg-gray-50">
                                <th class="text-left px-6 py-3 text-xs font-semibold text-gray-500">Name</th>
                                <th class="text-left px-6 py-3 text-xs font-semibold text-gray-500">Email</th>
                                <th class="text-left px-6 py-3 text-xs font-semibold text-gray-500">Action</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% for (Client c : clients) { %>
                            <tr class="border-t border-gray-50 hover:bg-gray-50 transition-colors" id="client-row-<%= c.getId() %>">
                                <td class="px-6 py-3">
                                    <div class="font-medium text-gray-800 text-sm"><%= c.getFullName() %></div>
                                    <div class="text-xs text-gray-400"><%= c.getPhone() %></div>
                                </td>
                                <td class="px-6 py-3 text-gray-500 text-xs"><%= c.getEmail() %></td>
                                <td class="px-6 py-3">
                                    <a href="admin?action=deleteClient&id=<%= c.getId() %>"
                                       onclick="return confirm('Delete client <%= c.getFullName() %>?');"
                                       id="del-client-<%= c.getId() %>"
                                       class="text-xs px-3 py-1.5 bg-red-100 text-red-600 font-semibold rounded-lg hover:bg-red-200 transition-colors">
                                        Delete
                                    </a>
                                </td>
                            </tr>
                            <% } %>
                            <% if (clients.isEmpty()) { %>
                            <tr><td colspan="3" class="px-6 py-10 text-center text-gray-400 text-sm">No clients registered yet.</td></tr>
                            <% } %>
                        </tbody>
                    </table>
                </div>
            </div>

            <!-- Vendors Table -->
            <div class="bg-white rounded-3xl border border-gray-100 shadow-sm overflow-hidden">
                <div class="p-6 border-b border-gray-100 flex items-center justify-between">
                    <h2 class="text-lg font-bold text-gray-900">Vendor Moderation</h2>
                    <a href="vendor?action=register" class="text-xs px-3 py-1.5 bg-indigo-100 text-indigo-700 font-semibold rounded-lg hover:bg-indigo-200 transition-colors">+ Add Vendor</a>
                </div>
                <div class="overflow-x-auto">
                    <table class="w-full">
                        <thead>
                            <tr class="bg-gray-50">
                                <th class="text-left px-6 py-3 text-xs font-semibold text-gray-500">Business</th>
                                <th class="text-left px-6 py-3 text-xs font-semibold text-gray-500">Status</th>
                                <th class="text-left px-6 py-3 text-xs font-semibold text-gray-500">Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% for (Vendor v : vendors) {
                                String sc = "Active".equals(v.getStatus()) ? "bg-green-100 text-green-700" : "bg-red-100 text-red-700";
                            %>
                            <tr class="border-t border-gray-50 hover:bg-gray-50 transition-colors" id="vendor-row-<%= v.getId() %>">
                                <td class="px-6 py-3">
                                    <div class="font-medium text-gray-800 text-sm"><%= v.getBusinessName() %></div>
                                    <div class="text-xs text-gray-400"><%= v.getCategory() %> · <%= v.getLocation() %></div>
                                </td>
                                <td class="px-6 py-3">
                                    <span class="px-2 py-1 rounded-full text-xs font-bold <%= sc %>"><%= v.getStatus() %></span>
                                </td>
                                <td class="px-6 py-3">
                                    <div class="flex gap-1">
                                        <% if ("Active".equals(v.getStatus())) { %>
                                        <a href="admin?action=suspendVendor&id=<%= v.getId() %>"
                                           id="suspend-<%= v.getId() %>"
                                           class="text-xs px-2 py-1 bg-amber-100 text-amber-700 font-semibold rounded-lg hover:bg-amber-200 transition-colors">Suspend</a>
                                        <% } else { %>
                                        <a href="admin?action=activateVendor&id=<%= v.getId() %>"
                                           id="activate-<%= v.getId() %>"
                                           class="text-xs px-2 py-1 bg-green-100 text-green-700 font-semibold rounded-lg hover:bg-green-200 transition-colors">Activate</a>
                                        <% } %>
                                        <a href="vendor?action=delete&id=<%= v.getId() %>"
                                           onclick="return confirm('Delete vendor?');"
                                           id="del-vendor-<%= v.getId() %>"
                                           class="text-xs px-2 py-1 bg-red-100 text-red-600 font-semibold rounded-lg hover:bg-red-200 transition-colors">Delete</a>
                                    </div>
                                </td>
                            </tr>
                            <% } %>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>

        <!-- Add Admin Form -->
        <div class="mt-6 bg-white rounded-3xl border border-gray-100 shadow-sm p-6">
            <h2 class="text-lg font-bold text-gray-900 mb-5">Register New Admin</h2>
            <form action="admin" method="POST" class="grid grid-cols-2 md:grid-cols-4 gap-4">
                <input type="hidden" name="action" value="addAdmin">
                <input type="text" name="fullName" id="new-admin-name" placeholder="Full Name" required
                       class="px-4 py-2.5 rounded-xl border border-gray-200 focus:ring-2 focus:ring-indigo-400 outline-none text-sm">
                <input type="email" name="email" id="new-admin-email" placeholder="Email" required
                       class="px-4 py-2.5 rounded-xl border border-gray-200 focus:ring-2 focus:ring-indigo-400 outline-none text-sm">
                <input type="password" name="password" id="new-admin-pass" placeholder="Password" required
                       class="px-4 py-2.5 rounded-xl border border-gray-200 focus:ring-2 focus:ring-indigo-400 outline-none text-sm">
                <div class="flex gap-2">
                    <select name="adminLevel" id="new-admin-level"
                            class="flex-1 px-4 py-2.5 rounded-xl border border-gray-200 focus:ring-2 focus:ring-indigo-400 outline-none text-sm bg-white">
                        <option>Moderator</option>
                        <option>Super</option>
                    </select>
                    <input type="text" name="phone" value="0000000000" hidden>
                    <button type="submit" id="add-admin-btn"
                            class="px-4 py-2.5 bg-indigo-600 text-white font-semibold rounded-xl hover:bg-indigo-700 transition-colors text-sm">Add</button>
                </div>
            </form>
        </div>
    </div>
</body>


<footer style="text-align: center; padding: 24px 16px; margin-top: 40px; border-top: 1px solid #e5e7eb; color: #6b7280; font-size: 14px;">
    © 2026 MelodyMart | Designed &amp; Developed by
    <a href="https://github.com/semalskills" target="_blank" style="color: #1459b6; font-weight: 600; text-decoration: none;">
        Semal Senarathna
    </a>
</footer>


</body>
</html>
