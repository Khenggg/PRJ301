<%@page contentType="text/html" pageEncoding="UTF-8" %>
    </div><!-- end main-content -->
    </div><!-- end app-layout -->
    <script>
        // Highlight active sidebar link
        (function () {
            var links = document.querySelectorAll('.sidebar-nav a');
            var path = window.location.href;
            links.forEach(function (a) {
                if (path.indexOf(a.id.replace('nav-', '').replace('-', '')) !== -1 ||
                    path.indexOf(a.getAttribute('href')) !== -1) {
                    a.classList.add('active');
                }
            });
        })();
    </script>
    </body>

    </html>