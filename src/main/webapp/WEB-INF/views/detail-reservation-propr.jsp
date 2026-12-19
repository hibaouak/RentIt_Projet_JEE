<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Detail reservation | RentIt</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/style.css">
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/proprietaire.css">
</head>

<body class="owner-page">

<%@ include file="components/navbar-proprietaire.jsp" %>

<main class="container owner-main">

    <header class="owner-heading">
        <div>
            <span class="owner-eyebrow">Suivi de location</span>

            <h1>
                Reservation #<c:out value="${reservation.id}" />
            </h1>

            <p class="owner-subtitle">
                Informations, caution et litiges de cette location.
            </p>
        </div>

        <a class="btn btn-outline"
           href="${pageContext.request.contextPath}/demandes">
            Retour aux demandes
        </a>
    </header>

    <c:if test="${param.success eq '1'}">
        <div class="owner-success">
            Operation effectuee avec succes.
        </div>
    </c:if>

    <section class="owner-panel">
        <h2>Informations de la reservation</h2>

        <div class="owner-table-wrap">
            <table>
                <tbody>
                <tr>
                    <th scope="row">Materiel</th>
                    <td><c:out value="${reservation.annonce.titre}" /></td>
                </tr>
                <tr>
                    <th scope="row">Locataire</th>
                    <td><c:out value="${reservation.locataire.nom}" /></td>
                </tr>
                <tr>
                    <th scope="row">Date de debut</th>
                    <td><c:out value="${reservation.dateDebut}" /></td>
                </tr>
                <tr>
                    <th scope="row">Date de fin</th>
                    <td><c:out value="${reservation.dateFin}" /></td>
                </tr>
                <tr>
                    <th scope="row">Statut</th>
                    <td>
                        <span class="owner-badge">
                            <c:out value="${reservation.statut}" />
                        </span>
                    </td>
                </tr>
                </tbody>
            </table>
        </div>
    </section>

    <section class="owner-panel">
        <h2>Caution simulee</h2>

        <c:choose>
            <c:when test="${empty caution}">
                <p class="owner-subtitle">
                    Aucune caution definie pour cette reservation.
                </p>

                <c:if test="${reservation.statut eq 'CONFIRMEE'}">
                    <form method="post"
                          action="${pageContext.request.contextPath}/cautions">

                        <input type="hidden" name="action" value="creer">
                        <input type="hidden" name="reservationId"
                               value="${reservation.id}">

                        <label for="montant">Montant de la caution (DH)</label><br>

                        <input type="number" id="montant" name="montant"
                               min="0.01" max="99999999.99"
                               step="0.01" required><br>

                        <button type="submit">Definir la caution</button>
                    </form>
                </c:if>
            </c:when>

            <c:otherwise>
                <p>
                    Montant :
                    <strong>
                        <fmt:formatNumber
                                value="${caution.montant}"
                                minFractionDigits="2"
                                maxFractionDigits="2" /> DH
                    </strong>
                </p>

                <p>
                    Statut :
                    <span class="owner-badge">
                        <c:out value="${caution.statut}" />
                    </span>
                </p>

                <c:if test="${caution.statut eq 'EN_ATTENTE'}">
                    <p class="owner-subtitle">
                        Le depot simule de la caution est effectue
                        par le locataire.
                    </p>
                </c:if>

                <c:if test="${caution.statut eq 'DEPOSEE'
                              and reservation.statut eq 'TERMINEE'}">

                    <form method="post"
                          action="${pageContext.request.contextPath}/cautions">

                        <input type="hidden" name="action" value="restituer">
                        <input type="hidden" name="reservationId"
                               value="${reservation.id}">

                        <button type="submit">Restituer la caution</button>
                    </form>

                    <p class="owner-subtitle">
                        Le service refuse la restitution si un litige
                        reste ouvert.
                    </p>
                </c:if>
            </c:otherwise>
        </c:choose>
    </section>

    <section class="owner-panel">
        <h2>Litiges</h2>

        <c:if test="${empty litiges}">
            <p class="owner-subtitle">
                Aucun litige signale pour cette reservation.
            </p>
        </c:if>

        <c:forEach items="${litiges}" var="l">
            <article>
                <h3>Litige #<c:out value="${l.id}" /></h3>

                <p><c:out value="${l.description}" /></p>

                <p>
                    <span class="owner-badge">
                        <c:out value="${l.statut}" />
                    </span>
                </p>

                <p class="owner-subtitle">
                    Cree le <c:out value="${l.dateCreation}" />
                </p>

                <c:if test="${l.statut eq 'OUVERT'}">
                    <form method="post"
                          action="${pageContext.request.contextPath}/litiges">

                        <input type="hidden" name="action" value="cloturer">
                        <input type="hidden" name="reservationId"
                               value="${reservation.id}">
                        <input type="hidden" name="litigeId" value="${l.id}">

                        <button type="submit" class="btn btn-outline">
                            Cloturer le litige
                        </button>
                    </form>
                </c:if>

                <hr>
            </article>
        </c:forEach>

        <c:if test="${reservation.statut eq 'CONFIRMEE'
                      or reservation.statut eq 'TERMINEE'}">

            <h3>Signaler un probleme</h3>

            <form method="post"
                  action="${pageContext.request.contextPath}/litiges">

                <input type="hidden" name="action" value="signaler">
                <input type="hidden" name="reservationId"
                       value="${reservation.id}">

                <label for="description">Description du probleme</label><br>

                <textarea id="description" name="description"
                          rows="4" maxlength="2000"
                          placeholder="Decrivez le probleme rencontre..."
                          required></textarea><br>

                <button type="submit">Signaler le litige</button>
            </form>
        </c:if>
    </section>

</main>

</body>
</html>