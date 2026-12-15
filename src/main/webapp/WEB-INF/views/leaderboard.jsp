<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Leaderboard | MeetCode</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/leaderboard.css">
</head>
<body>
<jsp:include page="navbar.jsp"/>
<main class="board">
    <header>
        <div>
            <h1>Leaderboard</h1>
            <p>Ranked by unique problems solved. Tied scores share a rank.</p>
        </div>
        <span class="players">${standings.size()} Coders</span>
    </header>
    <c:if test="${not empty mine}">
        <a class="summary" href="#my-rank">
            <span>Your rank<b>#${mine.place}</b></span>
            <span>Solved<b>${mine.solved}</b></span>
            <span>Acceptance<b>${mine.acceptance}%</b></span>
            <span class="jump">Find me ↓</span>
        </a>
    </c:if>
    <c:choose>
        <c:when test="${empty standings}"><p>No Coders yet.</p></c:when>
        <c:otherwise>
            <div class="standings"><table aria-label="Player rankings">
                <thead><tr><th>Rank</th><th>Username</th><th>Solved</th><th>Acceptance rate</th></tr></thead>
                <tbody>
                <c:forEach items="${standings}" var="row">
                    <c:set var="isMine" value="${not empty mine and row.username eq mine.username}"/>
                    <tr class="${isMine ? 'mine' : ''}">
                        <td><span class="position top-${row.place}">#${row.place}</span></td>
                        <td><c:out value="${row.username}"/>
                            <c:if test="${isMine}"><strong id="my-rank" style="scroll-margin-top:120px">You</strong></c:if>
                        </td>
                        <td>${row.solved}</td>
                        <td>
                            <span class="rate">
                                <span class="track" aria-hidden="true"><i style="width:${row.acceptance}%"></i></span>
                                ${row.acceptance}%
                            </span>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table></div>
            <p>Acceptance rate = accepted submissions ÷ total submissions × 100.</p>
        </c:otherwise>
    </c:choose>
</main>
</body>
</html>
