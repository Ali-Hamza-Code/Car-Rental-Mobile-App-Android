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

// Build update query dynamically
$updates = [];
$params = [];
$types = "";

$fields = [
    'name' => 's',
    'type_id' => 'i',
    'brand' => 's',
    'model' => 's',
    'year' => 'i',
    'color' => 's',
    'license_plate' => 's',
    'daily_price' => 'd',
    'image_url' => 's',
    'description' => 's',
    'seats' => 'i',
    'fuel_type' => 's',
    'transmission' => 's',
    'is_available' => 'i',
    'is_featured' => 'i'
];

foreach ($fields as $field => $type) {
    if (isset($data[$field])) {
        $updates[] = "$field = ?";
        $params[] = $data[$field];
        $types .= $type;
    }
}

if (empty($updates)) {
    echo json_encode(['success' => false, 'message' => 'No fields to update']);
    $conn->close();
    exit;
}

$params[] = $carId;
$types .= "i";

$sql = "UPDATE cars SET " . implode(", ", $updates) . " WHERE id = ?";
$stmt = $conn->prepare($sql);
$stmt->bind_param($types, ...$params);

if ($stmt->execute()) {
    // Get the updated car
    $stmt2 = $conn->prepare("SELECT c.*, ct.name as type_name FROM cars c LEFT JOIN car_types ct ON c.type_id = ct.id WHERE c.id = ?");
    $stmt2->bind_param("i", $carId);
    $stmt2->execute();
    $car = $stmt2->get_result()->fetch_assoc();
    $stmt2->close();

    echo json_encode([
        'success' => true,
        'message' => 'Car updated successfully',
        'car' => $car
    ]);
} else {
    echo json_encode(['success' => false, 'message' => 'Failed to update car: ' . $stmt->error]);
}

$stmt->close();
$conn->close();
?>