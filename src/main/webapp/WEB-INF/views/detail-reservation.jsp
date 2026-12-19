<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
</head>
<body>

<c:set var="proprietaire"
       value="${sessionScope.utilisateur.role eq 'PROPRIETAIRE'}"/>


    <c:if test="${param.success eq '1'}">
    </c:if>


                    <c:out value="${reservation.annonce.titre}"/>
                    Locataire :
                    <c:out value="${reservation.locataire.nom}"/>


            <c:choose>
                <c:when test="${empty caution}">

                    <c:if test="${proprietaire
                                  and reservation.statut eq 'CONFIRMEE'}">


                                   value="${reservation.id}">


                        </form>
                    </c:if>
                </c:when>

                <c:otherwise>

                    <c:if test="${proprietaire
                                  and caution.statut eq 'DEPOSEE'


                                   value="${reservation.id}">

                        </form>

                    </c:if>
                                        </c:otherwise>
                                    </c:choose>






                                           value="${reservation.id}">

                                </form>
                            </c:if>

                        </article>
                    </c:forEach>




                           value="${reservation.id}">


                </form>
            </c:if>


        <c:choose>
            </c:when>
            <c:otherwise>
            </c:otherwise>
        </c:choose>

</body>
</html>