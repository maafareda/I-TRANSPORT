// ============================================================
//  student.js — Gère réservations dans student.html
// ============================================================

// Charger les réservations depuis le serveur
async function load() {
    try {
        const response = await fetch('../php/student.php?do=get');
        const data     = await response.json();

        if (!data.ok) {
            document.getElementById('resaBody').innerHTML =
                '<tr><td colspan="6" style="color:red">' + data.msg + '</td></tr>';
            return;
        }

        // Mettre à jour les stats
        document.getElementById('totalReservations').textContent = data.total;
        document.getElementById('confirmedCount').textContent    = data.conf;

        // Remplir le tableau
        const tbody = document.getElementById('resaBody');

        if (data.list.length === 0) {
            tbody.innerHTML = '<tr><td colspan="6" style="color:#64748b">Aucune réservation.</td></tr>';
            return;
        }

        tbody.innerHTML = '';
        data.list.forEach(function(resa, index) {
            // Badge couleur selon statut
            const classe = resa.statut === 'confirmee'  ? 'confirmee'
                         : resa.statut === 'annulee'    ? 'annulee'
                         : 'en_attente';

            tbody.innerHTML +=
                '<tr>' +
                '<td>' + (index + 1)  + '</td>' +
                '<td>' + resa.origine + '</td>' +
                '<td>' + resa.dest    + '</td>' +
                '<td>' + resa.date    + '</td>' +
                '<td>' + resa.heure   + '</td>' +
                '<td><span class="badge ' + classe + '">' + resa.statut + '</span></td>' +
                '</tr>';
        });

    } catch (e) {
        document.getElementById('resaBody').innerHTML =
            '<tr><td colspan="6" style="color:red">Erreur de chargement.</td></tr>';
    }
}

// Soumettre une nouvelle réservation
async function reserver() {
    const origin = document.getElementById('origin').value.trim();
    const dest   = document.getElementById('destination').value.trim();
    const date   = document.getElementById('date').value;
    const time   = document.getElementById('time').value;
    const msg    = document.getElementById('formMsg');

    // Vérification côté client
    if (!origin || !dest || !date || !time) {
        msg.style.color   = 'red';
        msg.textContent   = 'Veuillez remplir tous les champs.';
        return;
    }

    // Préparation des données
    const fd = new FormData();
    fd.append('do',     'add');
    fd.append('origin', origin);
    fd.append('dest',   dest);
    fd.append('date',   date);
    fd.append('time',   time);

    // Envoi au serveur
    try {
        const response = await fetch('../php/student.php', { method: 'POST', body: fd });
        const data     = await response.json();

        if (data.ok) {
            msg.style.color = 'green';
            msg.textContent = 'Réservation effectuée avec succès !';
            load(); // Rafraîchir le tableau
        } else {
            msg.style.color = 'red';
            msg.textContent = data.msg;
        }
    } catch (e) {
        msg.style.color = 'red';
        msg.textContent = 'Erreur de connexion au serveur.';
    }
}

// Lancer le chargement au démarrage
load();
