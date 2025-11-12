document.addEventListener("DOMContentLoaded", function () {
    const input = document.getElementById("buscarCategoria");
    const lista = document.getElementById("listaCategorias");

    input.addEventListener("keyup", function () {
        const filtro = input.value.toLowerCase();
        const items = lista.querySelectorAll(".form-check");

        items.forEach(item => {
            const texto = item.textContent.toLowerCase();
            item.style.display = texto.includes(filtro) ? "" : "none";
        });
    });
});