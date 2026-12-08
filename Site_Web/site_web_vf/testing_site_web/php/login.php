<?php


session_start();
require 'config.php';
header('Content-Type: application/json');

// Refuser les requêtes qui ne sont pas POST
if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    exit(json_encode(['ok' => false, 'msg' => 'Méthode non autorisée']));
}

// Récupérer et nettoyer les champs
$email    = trim($_POST['email']    ?? '');
$password = trim($_POST['password'] ?? '');
$role     = trim($_POST['role']     ?? '');

// Vérifier que les champs sont remplis
if (!$email || !$password || !$role) {
    exit(json_encode(['ok' => false, 'msg' => 'Tous les champs sont requis']));
}

// Valider le format de l'email
if (!filter_var($email, FILTER_VALIDATE_EMAIL)) {
    exit(json_encode(['ok' => false, 'msg' => 'Email invalide']));
}

// Valider la longueur du mot de passe
if (strlen($password) < 3) {
    exit(json_encode(['ok' => false, 'msg' => 'Mot de passe trop court (min 3 caractères)']));
}

$redirect = false;

// Connexion ÉTUDIANT 
if ($role === 'etudiant') {
    $stmt = $pdo->prepare("SELECT id_etd, mp_etd FROM etudiant WHERE email_etd = ?");
    $stmt->execute([$email]);
    $user = $stmt->fetch();

    if ($user && $password === $user['mp_etd']) {
        $_SESSION['id']   = $user['id_etd'];
        $_SESSION['role'] = 'etudiant';
        $redirect = '../html/student.html';
    }

// Connexion CHAUFFEUR 
} elseif ($role === 'chauffeur') {
    $stmt = $pdo->prepare("SELECT id_chf, mp_chf FROM chauffeur WHERE email_chf = ?");
    $stmt->execute([$email]);
    $user = $stmt->fetch();

    if ($user && $password === $user['mp_chf']) {
        $_SESSION['id']   = $user['id_chf'];
        $_SESSION['role'] = 'chauffeur';
        $redirect = '../html/driver.html';
    }

// Connexion ADMIN 
} elseif ($role === 'admin') {
    $stmt = $pdo->prepare("SELECT id_adm, mp_adm FROM admin_sys WHERE email_adm = ?");
    $stmt->execute([$email]);
    $user = $stmt->fetch();

    if ($user && $password === $user['mp_adm']) {
        $_SESSION['id']   = $user['id_adm'];
        $_SESSION['role'] = 'admin';
        $redirect = '../html/admin.html';
    }

} else {
    exit(json_encode(['ok' => false, 'msg' => 'Rôle invalide']));
}

// Répondre selon le résultat
if ($redirect) {
    echo json_encode(['ok' => true, 'redirect' => $redirect]);
} else {
    echo json_encode(['ok' => false, 'msg' => 'Email ou mot de passe incorrect']);
}
?>
