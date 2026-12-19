
import { useRef, useMemo } from 'react';
import { useFrame } from '@react-three/fiber';
import * as THREE from 'three';

function RoundedBox({
  width,
  height,
  depth,
  radius = 0.12,
  color = '#64748b',
  ...props
}) {
  const shape = useMemo(() => {
    const s = new THREE.Shape();

    const x = -width / 2;
    const y = -height / 2;

    s.moveTo(x + radius, y);
    s.lineTo(x + width - radius, y);

    s.quadraticCurveTo(
      x + width, y,
      x + width, y + radius
    );

    s.lineTo(x + width, y + height - radius);

    s.quadraticCurveTo(
      x + width, y + height,
      x + width - radius, y + height
    );

    s.lineTo(x + radius, y + height);

    s.quadraticCurveTo(
      x, y + height,
      x, y + height - radius
    );

    s.lineTo(x, y + radius);

    s.quadraticCurveTo(
      x, y,
      x + radius, y
    );

    return s;
  }, [width, height, radius]);

  return (
    <mesh {...props}>
      <extrudeGeometry
        args={[
          shape,
          {
            depth,
            bevelEnabled: false,
            curveSegments: 16
          }
        ]}
      />

      <meshStandardMaterial
        color={color}
        metalness={0.65}
        roughness={0.3}
      />
    </mesh>
  );
}

function CameraLens({ position }) {
  return (
    <group position={position}>

      {/* Metallic camera ring */}
      <mesh rotation={[Math.PI / 2, 0, 0]}>
        <cylinderGeometry
          args={[0.17, 0.17, 0.07, 48]}
        />

        <meshStandardMaterial
          color="#94a3b8"
          metalness={0.85}
          roughness={0.2}
        />
      </mesh>

      {/* Dark camera lens */}
      <mesh
        position={[0, 0, -0.045]}
        rotation={[Math.PI / 2, 0, 0]}
      >
        <cylinderGeometry
          args={[0.135, 0.135, 0.04, 48]}
        />

        <meshStandardMaterial
          color="#080b14"
          metalness={0.4}
          roughness={0.1}
        />
      </mesh>

      {/* Inner optical glass */}
      <mesh
        position={[0, 0, -0.07]}
        rotation={[Math.PI / 2, 0, 0]}
      >
        <cylinderGeometry
          args={[0.075, 0.075, 0.015, 32]}
        />

        <meshStandardMaterial
          color="#172554"
          metalness={0.6}
          roughness={0.1}
        />
      </mesh>

    </group>
  );
}

export default function FloatingPhone() {
  const phoneRef = useRef();

  // Mouse-responsive animation
  useFrame((state, delta) => {
    if (!phoneRef.current) return;

    const time = state.clock.elapsedTime;

    const mouseX = state.pointer.x;
    const mouseY = state.pointer.y;

    const targetY =
      mouseX * 0.8 +
      Math.sin(time * 0.5) * 0.4;

    const targetX = -mouseY * 0.35;

    // Smooth horizontal rotation
    phoneRef.current.rotation.y =
      THREE.MathUtils.damp(
        phoneRef.current.rotation.y,
        targetY,
        4,
        delta
      );

    // Smooth vertical rotation
    phoneRef.current.rotation.x =
      THREE.MathUtils.damp(
        phoneRef.current.rotation.x,
        targetX,
        4,
        delta
      );

    // Floating animation
    phoneRef.current.position.y =
      Math.sin(time * 1.2) * 0.15;

    phoneRef.current.rotation.z = -0.08;
  });

  return (
    <group
      ref={phoneRef}
      rotation={[0, -0.35, -0.08]}
    >

      {/* Main metallic smartphone body */}
      <RoundedBox
        width={1.65}
        height={3.3}
        depth={0.16}
        radius={0.2}
        position={[0, 0, -0.08]}
        color="#64748b"
      />

      {/* Front black bezel */}
      <RoundedBox
        width={1.57}
        height={3.22}
        depth={0.025}
        radius={0.18}
        position={[0, 0, 0.08]}
        color="#080b14"
      />

      {/* Display */}
      <RoundedBox
        width={1.45}
        height={3.05}
        depth={0.015}
        radius={0.15}
        position={[0, 0, 0.105]}
        color="#123c49"
      />

      {/* Front camera cutout */}
      <RoundedBox
        width={0.46}
        height={0.12}
        depth={0.015}
        radius={0.055}
        position={[0, 1.32, 0.125]}
        color="#080b14"
      />

      {/* Mint display ring */}
      <mesh position={[0, -0.15, 0.14]}>
        <torusGeometry
          args={[0.52, 0.025, 16, 100]}
        />

        <meshStandardMaterial
          color="#00e5c3"
          emissive="#00e5c3"
          emissiveIntensity={1.2}
        />
      </mesh>

      {/* Violet display ring */}
      <mesh position={[0, -0.15, 0.14]}>
        <torusGeometry
          args={[0.37, 0.015, 16, 100]}
        />

        <meshStandardMaterial
          color="#9b6dff"
          emissive="#9b6dff"
          emissiveIntensity={1.1}
        />
      </mesh>

      {/* Rear camera module */}
      <RoundedBox
        width={0.85}
        height={0.9}
        depth={0.1}
        radius={0.15}
        position={[-0.28, 1.05, -0.19]}
        color="#475569"
      />

      {/* Triple rear cameras */}
      <CameraLens
        position={[-0.47, 1.28, -0.22]}
      />

      <CameraLens
        position={[-0.47, 0.84, -0.22]}
      />

      <CameraLens
        position={[-0.08, 1.06, -0.22]}
      />

      {/* Camera flash */}
      <mesh position={[-0.08, 1.38, -0.21]}>
        <sphereGeometry args={[0.065, 24, 24]} />

        <meshStandardMaterial
          color="#ffffff"
          emissive="#ffffff"
          emissiveIntensity={0.4}
        />
      </mesh>

      {/* Power button */}
      <mesh position={[0.84, 0.55, 0]}>
        <boxGeometry args={[0.05, 0.38, 0.09]} />

        <meshStandardMaterial
          color="#94a3b8"
          metalness={0.8}
          roughness={0.25}
        />
      </mesh>

      {/* Volume buttons */}
      {[0.75, 0.32].map((y) => (
        <mesh
          key={y}
          position={[-0.84, y, 0]}
        >
          <boxGeometry
            args={[0.05, 0.3, 0.09]}
          />

          <meshStandardMaterial
            color="#94a3b8"
            metalness={0.8}
            roughness={0.25}
          />
        </mesh>
      ))}

    </group>
  );
}
