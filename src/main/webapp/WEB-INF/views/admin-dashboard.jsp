<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="color-scheme" content="dark">
    <title>Admin Dashboard | MeetCode</title>

    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600&display=swap" rel="stylesheet">

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/globals.css">

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/admin-dashboard.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/profiles.css">
</head>

<body>

<%@ include file="navbar.jsp" %>

<div class="admin-dashboard">

    <div class="welcome-section">
        <h1>Admin Dashboard</h1>
        <p>Manage member access and inactive problems.</p>
    </div>

    <section id="members" class="inactive-problems">
        <h2>Member access</h2>
        <p>Deactivation blocks sign-in and hides the member from rankings. Submissions are preserved.</p>
        <c:if test="${not empty profileNotice}">
            <p role="status"><c:out value="${profileNotice}"/></p>
        </c:if>
        <c:if test="${empty members}"><p>No user profiles yet.</p></c:if>
        <div class="member-list">
            <c:forEach items="${members}" var="member">
                <c:set var="actionLabel" value="${member.deactivated ? 'Reactivate' : 'Deactivate'}"/>
                <form class="member-row" method="post"
                      action="${pageContext.request.contextPath}/admin/users/${member.id}/${member.deactivated ? 'reactivate' : 'deactivate'}"
                      onsubmit="return confirm(this.querySelector('button').textContent + ' for ' + this.querySelector('strong').textContent + '?')">
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                    <strong><c:out value="${member.username}"/></strong>
                    <span class="${member.deactivated ? 'paused' : 'enabled'}">${member.deactivated ? 'Inactive' : 'Active'}</span>
                    <button type="submit" class="btn btn-sm ${member.deactivated ? 'btn-ghost' : 'btn-danger'}">${actionLabel} profile</button>
                </form>
            </c:forEach>
        </div>
    </section>

    <div class="inactive-problems">

        <h2>Inactive Problems</h2>

        <c:choose>

            <c:when test="${not empty inactiveProblems}">

                <div class="table-wrap">

                <table>

                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Title</th>
                            <th>Difficulty</th>
                            <th>Actions</th>
                        </tr>
                    </thead>

                    <tbody>

                        <c:forEach var="problem" items="${inactiveProblems}">

                            <tr>

                                <td class="col-id">${problem.id}</td>

                                <td class="col-title"><c:out value="${problem.title}"/></td>

                                <td class="col-difficulty">
                                    <span class="badge ${fn:toLowerCase(problem.difficulty)}">${problem.difficulty}</span>
                                </td>

                                <td class="col-actions">

                                    <form action="${pageContext.request.contextPath}/admin/problems/${problem.id}/reactivate"
                                          method="post">

                                        <input type="hidden"
                                               name="${_csrf.parameterName}"
                                               value="${_csrf.token}">

                                        <button type="submit" class="btn btn-ghost btn-sm">
                                            Reactivate
                                        </button>

                                    </form>

                                    <form action="${pageContext.request.contextPath}/admin/problems/${problem.id}/delete"
                                          method="post"
                                          onsubmit="return confirm('Permanently delete this problem? Existing submissions will be preserved.');">

                                        <input type="hidden"
                                               name="${_csrf.parameterName}"
                                               value="${_csrf.token}">

                                        <button type="submit" class="btn btn-danger btn-sm">
                                            Permanently Delete
                                        </button>

                                    </form>

                                </td>

                            </tr>

                        </c:forEach>

                    </tbody>

                </table>

                </div>

            </c:when>

            <c:otherwise>

                <p class="empty-note">No inactive problems found. Problems you deactivate will appear here so you can restore them.</p>

            </c:otherwise>

        </c:choose>

    </div>

</div>

<%@ include file="footer.jsp" %>

</body>
</html>
