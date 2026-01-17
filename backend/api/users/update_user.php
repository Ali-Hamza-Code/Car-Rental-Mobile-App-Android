<?php
require_once '../../config/database.php';
setHeaders();

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    echo json_encode(['success' => false, 'message' => 'Invalid request method']);
    exit;
}

$data = json_decode(file_get_contents('php://input'), true);

if (empty($data['id'])) {
    echo json_encode(['success' => false, 'message' => 'User ID is required']);
    exit;
}

$conn = getConnection();
$userId = intval($data['id']);

$updates = [];
$params = [];
$types = "";

$allowedFields = ['full_name', 'phone', 'profile_image', 'is_active'];

foreach ($allowedFields as $field) {
    if (isset($data[$field])) {
        $updates[] = "$field = ?";
        if ($field === 'is_active') {
            $params[] = intval($data[$field]);
            $types .= "i";
        } else {
            $params[] = $data[$field];
            $types .= "s";
        }
    }
}

// Handle password update separately
if (!empty($data['password'])) {
    $updates[] = "password = ?";
    $params[] = password_hash($data['password'], PASSWORD_DEFAULT);
    $types .= "s";
}

if (empty($updates)) {
    echo json_encode(['success' => false, 'message' => 'No fields to update']);
    $conn->close();
    exit;
}

$params[] = $userId;
$types .= "i";

$sql = "UPDATE users SET " . implode(", ", $updates) . " WHERE id = ?";
$stmt = $conn->prepare($sql);
$stmt->bind_param($types, ...$params);

if ($stmt->execute()) {
    // Get updated user
    $stmt2 = $conn->prepare("SELECT id, email, full_name, phone, role, wallet_balance, profile_image, is_active FROM users WHERE id = ?");
    $stmt2->bind_param("i", $userId);
    $stmt2->execute();
    $user = $stmt2->get_result()->fetch_assoc();
    $stmt2->close();

    echo json_encode([
        'success' => true,
        'message' => 'User updated successfully',
        'user' => $user
    ]);
} else {
    echo json_encode(['success' => false, 'message' => 'Failed to update user: ' . $stmt->error]);
}

$stmt->close();
$conn->close();
?>