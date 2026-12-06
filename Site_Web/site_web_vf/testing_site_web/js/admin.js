// ============================================================
//  admin.js — Logique complète du panneau administrateur
// ============================================================


// ============================================================
//  NAVIGATION : afficher la bonne page selon le menu cliqué
// ============================================================

const pages = ['dashboard', 'reservations', 'etudiants', 'chauffeurs'];

function afficherPage(page) {
    // Cacher toutes les pages
    pages.forEach(function(p) {
        document.getElementById('page-' + p).classList.add('hidden');
    });
    // Afficher la page choisie
    document.getElementById('page-' + page).classList.remove('hidden');
}

// Clics sur le menu sidebar
document.querySelectorAll('.sidebar ul li').forEach(function(li) {
    li.addEventListener('click', function() {
        // Mettre à jour le style actif
        document.querySelectorAll('.sidebar ul li').forEach(function(item) {
            item.classList.remove('active');
        });
        li.classList.add('active');

        const page = li.dataset.page;
        afficherPage(page);

        // Charger les données de la page cliquée
        if (page === 'dashboard')    { chargerStats(); chargerReservations('dashboard-reservations', 'msg-dashboard'); }
        if (page === 'reservations') { chargerReservations('tableau-reservations', 'msg-reservations'); }
        if (page === 'etudiants')    { chargerEtudiants(); }
        if (page === 'chauffeurs')   { chargerChauffeurs(); }
    });
});


// ============================================================
//  DASHBOARD : statistiques
// ============================================================

async function chargerStats() {
    try {
        const response = await fetch('../php/admin.php?do=stats');
        const data     = await response.json();
        if (!data.ok) return;

        document.getElementById('nb_reservations').textContent   = data.nb_reservations;
        document.getElementById('nb_attente').textContent        = data.nb_attente;
        document.getElementById('nb_etudiants_stat').textContent = data.nb_etudiants;
        document.getElementById('nb_chauffeurs_stat').textContent= data.nb_chauffeurs;
    } catch (e) {
        console.error('Erreur stats :', e);
    }
}


// ============================================================
//  RÉSERVATIONS : afficher + actions
// ============================================================

async function chargerReservations(tbodyId, msgId) {
    const tbody = document.getElementById(tbodyId);
    tbody.innerHTML = '<tr><td colspan="8" class="loading">Chargement...</td></tr>';

    try {
        const response = await fetch('../php/admin.php?do=reservations');
        const data     = await response.json();

        if (!data.ok) {
            document.getElementById(msgId).textContent = data.msg;
            return;
        }

        if (data.list.length === 0) {
            tbody.innerHTML = '<tr><td colspan="8" class="loading">Aucune réservation.</td></tr>';
            return;
        }

        tbody.innerHTML = '';
        data.list.forEach(function(r, i) {
            // Badge couleur selon statut
            const classe = r.statut === 'confirmee' ? 'confirmee'
                         : r.statut === 'refusee'   ? 'refusee'
                         : 'en_attente';

            // Boutons : on n'affiche Confirmer/Refuser que si en attente
            let boutons = '';
            if (r.statut === 'en_attente') {
                boutons +=
                    '<button class="btn btn-ok" onclick="actionResa(' + r.id + ', \'confirmer\', \'' + tbodyId + '\', \'' + msgId + '\')">✔ Accepter</button>' +
                    '<button class="btn btn-non" onclick="actionResa(' + r.id + ', \'refuser\', \'' + tbodyId + '\', \'' + msgId + '\')">✘ Refuser</button>';
            }
            boutons += '<button class="btn btn-sup" onclick="actionResa(' + r.id + ', \'supprimer\', \'' + tbodyId + '\', \'' + msgId + '\')">🗑 Suppr.</button>';

            tbody.innerHTML +=
                '<tr>' +
                '<td>' + (i + 1)   + '</td>' +
                '<td>' + r.etudiant + '</td>' +
                '<td>' + r.depart   + '</td>' +
                '<td>' + r.dest     + '</td>' +
                '<td>' + r.date     + '</td>' +
                '<td>' + r.heure    + '</td>' +
                '<td><span class="badge ' + classe + '">' + r.statut + '</span></td>' +
                '<td><div class="btn-actions">' + boutons + '</div></td>' +
                '</tr>';
        });

    } catch (e) {
        tbody.innerHTML = '<tr><td colspan="8" style="color:red">Erreur de chargement.</td></tr>';
    }
}

// Confirmer / Refuser / Supprimer une réservation
async function actionResa(id, action, tbodyId, msgId) {
    const msg = document.getElementById(msgId);

    const fd = new FormData();
    fd.append('do',     'action_resa');
    fd.append('id',     id);
    fd.append('action', action);

    try {
        const response = await fetch('../php/admin.php', { method: 'POST', body: fd });
        const data     = await response.json();

        msg.style.color = data.ok ? 'green' : 'red';
        msg.textContent = data.msg;

        if (data.ok) {
            // Rafraîchir le tableau et les stats
            chargerReservations(tbodyId, msgId);
            chargerStats();
        }
    } catch (e) {
        msg.style.color = 'red';
        msg.textContent = 'Erreur serveur.';
    }
}


// ============================================================
//  ÉTUDIANTS : afficher + ajouter + supprimer
// ============================================================

async function chargerEtudiants() {
    const tbody = document.getElementById('tableau-etudiants');
    tbody.innerHTML = '<tr><td colspan="5" class="loading">Chargement...</td></tr>';

    try {
        const response = await fetch('../php/admin.php?do=etudiants');
        const data     = await response.json();

        if (!data.ok) {
            tbody.innerHTML = '<tr><td colspan="5" style="color:red">' + data.msg + '</td></tr>';
            return;
        }

        if (data.list.length === 0) {
            tbody.innerHTML = '<tr><td colspan="5" class="loading">Aucun étudiant.</td></tr>';
            return;
        }

        tbody.innerHTML = '';
        data.list.forEach(function(e, i) {
            tbody.innerHTML +=
                '<tr>' +
                '<td>' + (i + 1)  + '</td>' +
                '<td>' + e.prenom + '</td>' +
                '<td>' + e.nom    + '</td>' +
                '<td>' + e.email  + '</td>' +
                '<td><button class="btn btn-non" onclick="supprimerEtudiant(' + e.id + ')">🗑 Supprimer</button></td>' +
                '</tr>';
        });
    } catch (e) {
        tbody.innerHTML = '<tr><td colspan="5" style="color:red">Erreur de chargement.</td></tr>';
    }
}

async function ajouterEtudiant() {
    const prenom = document.getElementById('etd-prenom').value.trim();
    const nom    = document.getElementById('etd-nom').value.trim();
    const email  = document.getElementById('etd-email').value.trim();
    const mp     = document.getElementById('etd-mp').value;
    const msg    = document.getElementById('msg-etd');

    if (!prenom || !nom || !email || !mp) {
        msg.style.color = 'red';
        msg.textContent = 'Tous les champs sont requis.';
        return;
    }

    const fd = new FormData();
    fd.append('do',     'ajouter_etudiant');
    fd.append('prenom', prenom);
    fd.append('nom',    nom);
    fd.append('email',  email);
    fd.append('mp',     mp);

    try {
        const response = await fetch('../php/admin.php', { method: 'POST', body: fd });
        const data     = await response.json();

        msg.style.color = data.ok ? 'green' : 'red';
        msg.textContent = data.msg;

        if (data.ok) {
            // Vider le formulaire
            document.getElementById('etd-prenom').value = '';
            document.getElementById('etd-nom').value    = '';
            document.getElementById('etd-email').value  = '';
            document.getElementById('etd-mp').value     = '';
            chargerEtudiants();
            chargerStats();
        }
    } catch (e) {
        msg.style.color = 'red';
        msg.textContent = 'Erreur serveur.';
    }
}

async function supprimerEtudiant(id) {
    if (!confirm('Supprimer cet étudiant ?')) return;

    const fd = new FormData();
    fd.append('do', 'supprimer_etudiant');
    fd.append('id', id);

    try {
        const response = await fetch('../php/admin.php', { method: 'POST', body: fd });
        const data     = await response.json();

        const msg = document.getElementById('msg-etd');
        msg.style.color = data.ok ? 'green' : 'red';
        msg.textContent = data.msg;

        if (data.ok) { chargerEtudiants(); chargerStats(); }
    } catch (e) {}
}


// ============================================================
//  CHAUFFEURS : afficher + ajouter + supprimer
// ============================================================

async function chargerChauffeurs() {
    const tbody = document.getElementById('tableau-chauffeurs');
    tbody.innerHTML = '<tr><td colspan="5" class="loading">Chargement...</td></tr>';

    try {
        const response = await fetch('../php/admin.php?do=chauffeurs');
        const data     = await response.json();

        if (!data.ok) {
            tbody.innerHTML = '<tr><td colspan="5" style="color:red">' + data.msg + '</td></tr>';
            return;
        }

        if (data.list.length === 0) {
            tbody.innerHTML = '<tr><td colspan="5" class="loading">Aucun chauffeur.</td></tr>';
            return;
        }

        tbody.innerHTML = '';
        data.list.forEach(function(c, i) {
            tbody.innerHTML +=
                '<tr>' +
                '<td>' + (i + 1)  + '</td>' +
                '<td>' + c.prenom + '</td>' +
                '<td>' + c.nom    + '</td>' +
                '<td>' + c.email  + '</td>' +
                '<td><button class="btn btn-non" onclick="supprimerChauffeur(' + c.id + ')">🗑 Supprimer</button></td>' +
                '</tr>';
        });
    } catch (e) {
        tbody.innerHTML = '<tr><td colspan="5" style="color:red">Erreur de chargement.</td></tr>';
    }
}

async function ajouterChauffeur() {
    const prenom = document.getElementById('chf-prenom').value.trim();
    const nom    = document.getElementById('chf-nom').value.trim();
    const email  = document.getElementById('chf-email').value.trim();
    const mp     = document.getElementById('chf-mp').value;
    const msg    = document.getElementById('msg-chf');

    if (!prenom || !nom || !email || !mp) {
        msg.style.color = 'red';
        msg.textContent = 'Tous les champs sont requis.';
        return;
    }

    const fd = new FormData();
    fd.append('do',     'ajouter_chauffeur');
    fd.append('prenom', prenom);
    fd.append('nom',    nom);
    fd.append('email',  email);
    fd.append('mp',     mp);

    try {
        const response = await fetch('../php/admin.php', { method: 'POST', body: fd });
        const data     = await response.json();

        msg.style.color = data.ok ? 'green' : 'red';
        msg.textContent = data.msg;

        if (data.ok) {
            document.getElementById('chf-prenom').value = '';
            document.getElementById('chf-nom').value    = '';
            document.getElementById('chf-email').value  = '';
            document.getElementById('chf-mp').value     = '';
            chargerChauffeurs();
            chargerStats();
        }
    } catch (e) {
        msg.style.color = 'red';
        msg.textContent = 'Erreur serveur.';
    }
}

async function supprimerChauffeur(id) {
    if (!confirm('Supprimer ce chauffeur ?')) return;

    const fd = new FormData();
    fd.append('do', 'supprimer_chauffeur');
    fd.append('id', id);

    try {
        const response = await fetch('../php/admin.php', { method: 'POST', body: fd });
        const data     = await response.json();

        const msg = document.getElementById('msg-chf');
        msg.style.color = data.ok ? 'green' : 'red';
        msg.textContent = data.msg;

        if (data.ok) { chargerChauffeurs(); chargerStats(); }
    } catch (e) {}
}


// ============================================================
//  DÉMARRAGE : charger le dashboard au chargement de la page
// ============================================================
chargerStats();
chargerReservations('dashboard-reservations', 'msg-dashboard');
