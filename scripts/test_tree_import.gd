extends SceneTree

func _initialize():
    var scene = load("res://assets/models/tree_small_02/tree_small_02.gltf")

    if scene is PackedScene:
        var tree = scene.instantiate()
        var meshes = tree.find_children("*", "MeshInstance3D", true, false)

        print("TREE MODEL VERIFIED")
        print("MESH COUNT: ", meshes.size())

        for mesh in meshes:
            if mesh.mesh:
                print("MESH: ", mesh.name)
                print("DIMENSIONS: ", mesh.mesh.get_aabb().size)
                print("MODEL POSITION: ", mesh.mesh.get_aabb().position)

        tree.free()
    else:
        print("TREE MODEL LOAD FAILED")

    quit()
