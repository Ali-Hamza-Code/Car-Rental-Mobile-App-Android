<?php
require_once '../../config/database.php';
setHeaders();

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    echo json_encode(['success' => false, 'message' => 'Invalid request method']);
    exit;
}

$data = json_decode(file_get_contents('php://input'), true);

if (empty($data['id'])) {
    echo json_encode(['success' => false, 'message' => 'Car ID is required']);
    exit;
}

$conn = getConnection();
$carId = intval($data['id']);

// Check if car has active bookings
$stmt = $conn->prepare("SELECT COUNT(*) as count FROM bookings WHERE car_id = ? AND status IN ('pending', 'confirmed', 'in_progress')");
$stmt->bind_param("i", $carId);
$stmt->execute();
$result = $stmt->get_result()->fetch_assoc();
$stmt->close();

if ($result['count'] > 0) {
    echo json_encode(['success' => false, 'message' => 'Cannot delete car with active bookings']);
    $conn->close();
    exit;
}

$stmt = $conn->prepare("DELETE FROM cars WHERE id = ?");
$stmt->bind_param("i", $carId);

if ($stmt->execute()) {
    echo json_encode([
        'success' => true,
        'message' => 'Car deleted successfully'
    ]);
} else {
    echo json_encode(['success' => false, 'message' => 'Failed to delete car: ' . $stmt->error]);
}

$stmt->close();
$conn->close();
?>