<?php
require_once '../../config/database.php';
setHeaders();

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    echo json_encode(['success' => false, 'message' => 'Invalid request method']);
    exit;
}

$data = json_decode(file_get_contents('php://input'), true);

if (empty($data['id'])) {
    echo json_encode(['success' => false, 'message' => 'Booking ID is required']);
    exit;
}

$conn = getConnection();
$bookingId = intval($data['id']);

// Build update query
$updates = [];
$params = [];
$types = "";

if (isset($data['status'])) {
    $validStatuses = ['pending', 'confirmed', 'in_progress', 'completed', 'cancelled'];
    if (in_array($data['status'], $validStatuses)) {
        $updates[] = "status = ?";
        $params[] = $data['status'];
        $types .= "s";
    }
}

if (isset($data['payment_status'])) {
    $validPaymentStatuses = ['unpaid', 'paid', 'refunded'];
    if (in_array($data['payment_status'], $validPaymentStatuses)) {
        $updates[] = "payment_status = ?";
        $params[] = $data['payment_status'];
        $types .= "s";
    }
}

if (isset($data['employee_id'])) {
    $updates[] = "employee_id = ?";
    $params[] = intval($data['employee_id']);
    $types .= "i";
}

if (isset($data['notes'])) {
    $updates[] = "notes = ?";
    $params[] = $data['notes'];
    $types .= "s";
}

if (empty($updates)) {
    echo json_encode(['success' => false, 'message' => 'No fields to update']);
    $conn->close();
    exit;
}

$params[] = $bookingId;
$types .= "i";

$sql = "UPDATE bookings SET " . implode(", ", $updates) . " WHERE id = ?";
$stmt = $conn->prepare($sql);
$stmt->bind_param($types, ...$params);

if ($stmt->execute()) {
    echo json_encode([
        'success' => true,
        'message' => 'Booking updated successfully'
    ]);
} else {
    echo json_encode(['success' => false, 'message' => 'Failed to update booking: ' . $stmt->error]);
}

$stmt->close();
$conn->close();
?>