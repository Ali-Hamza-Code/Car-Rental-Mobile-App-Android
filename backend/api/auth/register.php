<?php
require_once '../../config/database.php';
setHeaders();

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    echo json_encode(['success' => false, 'message' => 'Invalid request method']);
    exit;
}

$data = json_decode(file_get_contents('php://input'), true);

// Validate required fields
$required = ['email', 'password', 'full_name', 'phone'];
foreach ($required as $field) {
    if (empty($data[$field])) {
        echo json_encode(['success' => false, 'message' => "Missing required field: $field"]);
        exit;
    }
}

$email = trim($data['email']);
$password = password_hash($data['password'], PASSWORD_DEFAULT);
$fullName = trim($data['full_name']);
$phone = trim($data['phone']);
$role = isset($data['role']) ? $data['role'] : 'customer';

// Validate email format
if (!filter_var($email, FILTER_VALIDATE_EMAIL)) {
    echo json_encode(['success' => false, 'message' => 'Invalid email format']);
    exit;
}

// Validate role
if (!in_array($role, ['customer', 'employee', 'manager'])) {
    $role = 'customer';
}

$conn = getConnection();

// Check if email already exists
$stmt = $conn->prepare("SELECT id FROM users WHERE email = ?");
$stmt->bind_param("s", $email);
$stmt->execute();
$result = $stmt->get_result();

if ($result->num_rows > 0) {
    echo json_encode(['success' => false, 'message' => 'Email already registered']);
    $stmt->close();
    $conn->close();
    exit;
}
$stmt->close();

// Insert new user
$stmt = $conn->prepare("INSERT INTO users (email, password, full_name, phone, role, wallet_balance) VALUES (?, ?, ?, ?, ?, 0.00)");
$stmt->bind_param("sssss", $email, $password, $fullName, $phone, $role);

if ($stmt->execute()) {
    $userId = $conn->insert_id;

    // Get the created user
    $stmt2 = $conn->prepare("SELECT id, email, full_name, phone, role, wallet_balance, created_at FROM users WHERE id = ?");
    $stmt2->bind_param("i", $userId);
    $stmt2->execute();
    $user = $stmt2->get_result()->fetch_assoc();
    $stmt2->close();

    echo json_encode([
        'success' => true,
        'message' => 'Registration successful',
        'user' => $user
    ]);
} else {
    echo json_encode(['success' => false, 'message' => 'Registration failed: ' . $stmt->error]);
}

$stmt->close();
$conn->close();
?>