extends CharacterBody3D

const WALK_SPEED = 5.0
const RUN_SPEED = 9.0
const JUMP_VELOCITY = 5.0
const MOUSE_SENSITIVITY = 0.003
const TOUCH_SENSITIVITY = 0.006

var gravity = 9.8
var camera_pitch = 0.0
var first_person = false

var move_touch = -1
var look_touch = -1
var move_origin = Vector2.ZERO
var move_input = Vector2.ZERO
var jump_requested = false
var run_requested = false

var camera_pivot: Node3D
var spring_arm: SpringArm3D
var camera: Camera3D
var player_mesh: MeshInstance3D

func _ready():
    gravity = float(ProjectSettings.get_setting("physics/3d/default_gravity"))
    add_to_group("player")

    var collision = CollisionShape3D.new()
    var capsule = CapsuleShape3D.new()
    capsule.radius = 0.4
    capsule.height = 1.8
    collision.shape = capsule
    collision.position.y = 0.9
    add_child(collision)

    player_mesh = MeshInstance3D.new()
    var body_mesh = CapsuleMesh.new()
    body_mesh.radius = 0.4
    body_mesh.height = 1.8
    player_mesh.mesh = body_mesh
    player_mesh.position.y = 0.9

    var body_material = StandardMaterial3D.new()
    body_material.albedo_color = Color(0.12, 0.22, 0.42)
    player_mesh.material_override = body_material
    add_child(player_mesh)

    camera_pivot = Node3D.new()
    camera_pivot.position.y = 1.55
    add_child(camera_pivot)

    spring_arm = SpringArm3D.new()
    spring_arm.spring_length = 4.5
    spring_arm.margin = 0.15
    camera_pivot.add_child(spring_arm)

    camera = Camera3D.new()
    camera.current = true
    camera.fov = 75.0
    spring_arm.add_child(camera)

    _setup_input()

    if not OS.has_feature("mobile"):
        Input.mouse_mode = Input.MOUSE_MODE_CAPTURED

func _setup_input():
    var actions = {
        "move_forward": [KEY_W, KEY_UP],
        "move_back": [KEY_S, KEY_DOWN],
        "move_left": [KEY_A, KEY_LEFT],
        "move_right": [KEY_D, KEY_RIGHT],
        "jump": [KEY_SPACE],
        "run": [KEY_SHIFT],
        "camera_toggle": [KEY_V]
    }

    for action in actions:
        if not InputMap.has_action(action):
            InputMap.add_action(action)

        for keycode in actions[action]:
            var key_event = InputEventKey.new()
            key_event.physical_keycode = keycode
            InputMap.action_add_event(action, key_event)

func _input(event):
    if event is InputEventMouseMotion:
        if Input.mouse_mode == Input.MOUSE_MODE_CAPTURED:
            _rotate_camera(event.relative, MOUSE_SENSITIVITY)

    if event is InputEventKey and event.pressed and not event.echo:
        if event.keycode == KEY_V:
            toggle_camera()

    if event is InputEventScreenTouch:
        var size = get_viewport().get_visible_rect().size
        if event.pressed:
            if event.position.x > size.x * 0.82 and event.position.y > size.y * 0.72:
                jump_requested = true
            elif event.position.x > size.x * 0.82 and event.position.y < size.y * 0.22:
                toggle_camera()
            elif event.position.x < size.x * 0.48 and move_touch == -1:
                move_touch = event.index
                move_origin = event.position
                move_input = Vector2.ZERO
            elif look_touch == -1:
                look_touch = event.index
        else:
            if event.index == move_touch:
                move_touch = -1
                move_input = Vector2.ZERO
            if event.index == look_touch:
                look_touch = -1

    if event is InputEventScreenDrag:
        if event.index == move_touch:
            move_input = (event.position - move_origin).limit_length(65.0) / 65.0
        elif event.index == look_touch:
            _rotate_camera(event.relative, TOUCH_SENSITIVITY)

func _rotate_camera(relative: Vector2, sensitivity: float):
    camera_pivot.rotation.y -= relative.x * sensitivity
    camera_pitch -= relative.y * sensitivity
    camera_pitch = clamp(camera_pitch, deg_to_rad(-75), deg_to_rad(75))
    camera_pivot.rotation.x = camera_pitch

func toggle_camera():
    first_person = not first_person
    spring_arm.spring_length = 0.05 if first_person else 4.5
    player_mesh.visible = not first_person

func _physics_process(delta):
    if not is_on_floor():
        velocity.y -= gravity * delta

    if (Input.is_action_just_pressed("jump") or jump_requested) and is_on_floor():
        velocity.y = JUMP_VELOCITY

    jump_requested = false

    var input_dir = Input.get_vector(
        "move_left", "move_right",
        "move_forward", "move_back"
    )

    if move_input.length() > 0.12:
        input_dir = Vector2(move_input.x, -move_input.y)

    var direction = Vector3(input_dir.x, 0, input_dir.y)
    direction = direction.rotated(Vector3.UP, camera_pivot.rotation.y)

    var speed = RUN_SPEED if (
        Input.is_action_pressed("run") or run_requested
    ) else WALK_SPEED

    if direction.length() > 0.05:
        direction = direction.normalized()
        velocity.x = direction.x * speed
        velocity.z = direction.z * speed
        if not first_person:
            var target = global_position + direction
            look_at(Vector3(target.x, global_position.y, target.z))
    else:
        velocity.x = move_toward(velocity.x, 0, WALK_SPEED * 4 * delta)
        velocity.z = move_toward(velocity.z, 0, WALK_SPEED * 4 * delta)

    move_and_slide()
