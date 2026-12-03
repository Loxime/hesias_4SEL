<%@ page contentType="text/html;charset=UTF-8" %>
<%-- Footer : classements, affichés aux utilisateurs connectés (données ajoutées par FooterInterceptor).
     Tous les liens s'ouvrent dans un nouvel onglet. --%>
        </main>
        <security:authorize access="isAuthenticated()">
            <%-- Espace extensible : repousse le footer en bas de la fenêtre quand la page est courte --%>
            <div class="footer-spacer"></div>
            <footer class="site-footer py-4">
                <div class="container">
                    <div class="row">
                        <section class="col-md-4 mb-3 footer-most-reviewed">
                            <h2>Les jeux les plus commentés</h2>
                            <ol>
                                <c:forEach items="${footerMostReviewedGames}" var="footerGame">
                                    <li>
                                        <a href="${contextPath}${UrlRoute.URL_GAME}/${fn:escapeXml(footerGame.slug())}"
                                           target="_blank" rel="noopener">${fn:escapeXml(footerGame.name())}</a>
                                        <span class="footer-detail">(${footerGame.reviewCount()} avis)</span>
                                    </li>
                                </c:forEach>
                            </ol>
                        </section>
                        <section class="col-md-4 mb-3 footer-best-reviews">
                            <h2>Les avis les mieux notés</h2>
                            <ol>
                                <c:forEach items="${footerBestRatedReviews}" var="footerReview">
                                    <li>
                                        <a href="${contextPath}${UrlRoute.URL_GAME}/${fn:escapeXml(footerReview.game.slug)}#game-reviews"
                                           target="_blank" rel="noopener">${fn:escapeXml(footerReview.game.name)}</a>
                                        <span class="footer-detail">
                                            ${jspUtils.getStringRating(footerReview.rating)} / 20
                                            par ${fn:escapeXml(footerReview.gamer.nickname)}
                                        </span>
                                    </li>
                                </c:forEach>
                            </ol>
                        </section>
                        <section class="col-md-4 mb-3 footer-top-genres">
                            <h2>Les genres les plus représentés</h2>
                            <ol>
                                <c:forEach items="${footerTopGenres}" var="footerGenre">
                                    <li>
                                        <a href="${contextPath}${UrlRoute.URL_GAME}?genre=${fn:escapeXml(footerGenre.slug())}"
                                           target="_blank" rel="noopener">${fn:escapeXml(footerGenre.name())}</a>
                                        <span class="footer-detail">(${footerGenre.gameCount()} jeux)</span>
                                    </li>
                                </c:forEach>
                            </ol>
                        </section>
                    </div>
                </div>
            </footer>
        </security:authorize>
    </body>
</html>
