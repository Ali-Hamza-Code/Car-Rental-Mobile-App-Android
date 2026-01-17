<?php
require_once '../../config/database.php';
setHeaders();

if ($_SERVER['REQUEST_METHOD'] !== 'GET') {
    echo json_encode(['success' => false, 'message' => 'Invalid request method']);
    exit;
}

$conn = getConnection();

$sql = "SELECT * FROM car_types ORDER BY name";
$result = $conn->query($sql);

$types = [];
while ($row = $result->fetch_assoc()) {
    $types[] = $row;
}

echo json_encode([
    'success' => true,
    'types' => $types
]);

$conn->close();
?>