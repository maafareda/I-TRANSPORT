<?php


session_start();
require 'config.php';
header('Content-Type: application/json');

// Vérifier que l'utilisateur est bien connecté en tant qu'étudiant
if (!isset($_SESSION['role']) || $_SESSION['role'] !== 'etudiant') {
    exit(json_encode(['ok' => false, 'msg' => 'Accès refusé : vous devez être étudiant']));
}

$id_etudiant = $_SESSION['id'];
$do = $_GET['do'] ?? $_POST['do'] ?? '';


// ============================================================
//  GET : Récupérer les réservations de l'étudiant
// ============================================================
if ($_SERVER['REQUEST_METHOD'] === 'GET' && $do === 'get') {

    $stmt = $pdo->prepare("
        SELECT
            t.lieu_dpr              AS origine,
            t.destination           AS dest,
            DATE(r.date_hr_res)     AS date,
            TIME(r.date_hr_res)     AS heure,
            r.statut
        FROM reservation r
        JOIN trajet t ON r.id_traj = t.id_traj
        WHERE r.id_etd = ?
        ORDER BY r.date_hr_res DESC
    ");
    $stmt->execute([$id_etudiant]);
    $rows = $stmt->fetchAll();

    $total = count($rows);
    $conf  = 0;
    foreach ($rows as $row) {
        if ($row['statut'] === 'confirmee') $conf++;
    }

    echo json_encode(['ok' => true, 'total' => $total, 'conf' => $conf, 'list' => $rows]);
    exit;
}


// ============================================================
//  POST : Ajouter une nouvelle réservation
// ============================================================
if ($_SERVER['REQUEST_METHOD'] === 'POST' && $do === 'add') {

    // Récupérer et nettoyer les champs
    $origin = trim($_POST['origin'] ?? '');
    $dest   = trim($_POST['dest']   ?? '');
    $date   = trim($_POST['date']   ?? '');
    $time   = trim($_POST['time']   ?? '');

    // Vérifier que les champs sont remplis
    if (!$origin || !$dest || !$date || !$time) {
        exit(json_encode(['ok' => false, 'msg' => 'Tous les champs sont requis']));
    }

    // Valider le format de la date (YYYY-MM-DD)
    if (!preg_match('/^\d{4}-\d{2}-\d{2}$/', $date)) {
        exit(json_encode(['ok' => false, 'msg' => 'Format de date invalide']));
    }

    // Valider le format de l'heure (HH:MM)
    if (!preg_match('/^\d{2}:\d{2}$/', $time)) {
        exit(json_encode(['ok' => false, 'msg' => 'Format d\'heure invalide']));
    }

    // Chercher un trajet disponible
    $stmt = $pdo->prepare("
        SELECT id_traj FROM trajet
        WHERE lieu_dpr = ? AND destination = ? AND disponi = 1
    ");
    $stmt->execute([$origin, $dest]);
    $trajet = $stmt->fetch();

    if (!$trajet) {
        exit(json_encode(['ok' => false, 'msg' => 'Aucun trajet disponible pour ce trajet']));
    }

    // Insérer la réservation
    $date_heure = $date . ' ' . $time . ':00';
    $insert = $pdo->prepare("
        INSERT INTO reservation (date_hr_res, statut, id_etd, id_traj)
        VALUES (?, 'en_attente', ?, ?)
    ");
    $insert->execute([$date_heure, $id_etudiant, $trajet['id_traj']]);

    echo json_encode(['ok' => true]);
    exit;
}


// Action inconnue
echo json_encode(['ok' => false, 'msg' => 'Action non reconnue']);
?>
