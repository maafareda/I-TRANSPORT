

async function login() {
    const email    = document.getElementById('email').value.trim();
    const password = document.getElementById('password').value.trim();
    const role     = document.getElementById('role').value;
    const msg      = document.getElementById('msg');

    // Vérification côté client
    if (!email || !password) {
        msg.textContent = 'Veuillez remplir tous les champs.';
        return;
    }

    // Préparation des données à envoyer
    const fd = new FormData();
    fd.append('email',    email);
    fd.append('password', password);
    fd.append('role',     role);

    // Envoi au serveur
    try {
        const response = await fetch('../php/login.php', { method: 'POST', body: fd });
        const data     = await response.json();

        if (data.ok) {
            // Connexion réussie → redirection
            window.location.href = data.redirect;
        } else {
            // Affichage du message d'erreur
            msg.textContent = data.msg;
        }
    } catch (e) {
        msg.textContent = 'Erreur de connexion au serveur.';
    }
}

// Appuyer sur Entrée = cliquer sur le bouton
document.addEventListener('keydown', function(e) {
    if (e.key === 'Enter') login();
});
