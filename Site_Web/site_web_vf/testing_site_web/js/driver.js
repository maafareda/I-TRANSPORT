

// Charger les trajets depuis le serveur
async function load() {
    try {
        const response = await fetch('../php/driver.php?do=get');
        const data     = await response.json();

        // Si erreur serveur
        if (!data.ok) {
            document.getElementById('tripsBody').innerHTML =
                '<tr><td colspan="4" style="color:red">' + data.msg + '</td></tr>';
            return;
        }

        // Mettre à jour les stats
        document.getElementById('totalTrips').textContent = data.total;
        document.getElementById('inProgress').textContent = data.encours;

        // Remplir le tableau
        const tbody = document.getElementById('tripsBody');

        if (data.list.length === 0) {
            tbody.innerHTML = '<tr><td colspan="4" style="color:#64748b">Aucun trajet assigné.</td></tr>';
            return;
        }

        tbody.innerHTML = '';
        data.list.forEach(function(trajet, index) {
            // Choisir la couleur du badge selon le statut
            const classe = trajet.statut === 'en_cours' ? 'en_cours'
                         : trajet.statut === 'termine'  ? 'termine'
                         : 'a_venir';

            tbody.innerHTML +=
                '<tr>' +
                '<td>' + (index + 1) + '</td>' +
                '<td>' + trajet.depart + '</td>' +
                '<td>' + trajet.dest   + '</td>' +
                '<td><span class="badge ' + classe + '">' + trajet.statut + '</span></td>' +
                '</tr>';
        });

    } catch (e) {
        document.getElementById('tripsBody').innerHTML =
            '<tr><td colspan="4" style="color:red">Erreur de chargement.</td></tr>';
    }
}

// Lancer le chargement au démarrage de la page
load();
