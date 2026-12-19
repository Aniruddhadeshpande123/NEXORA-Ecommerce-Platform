
import { useRef } from 'react';
import { useFrame } from '@react-three/fiber';

export default function OrbitalRings() {
  const ringOne = useRef();
  const ringTwo = useRef();
  const ringThree = useRef();

  useFrame((state, delta) => {
    if (ringOne.current) {
      ringOne.current.rotation.y += delta * 0.25;
    }

    if (ringTwo.current) {
      ringTwo.current.rotation.x += delta * 0.18;
    }

    if (ringThree.current) {
      ringThree.current.rotation.z += delta * 0.2;
    }
  });

  return (
    <group>

      {/* Mint orbital ring */}
      <mesh
        ref={ringOne}
        rotation={[Math.PI / 3, 0, Math.PI / 6]}
      >
        <torusGeometry args={[2.05, 0.018, 12, 120]} />

        <meshBasicMaterial
          color="#00e5c3"
          transparent
          opacity={0.7}
        />
      </mesh>

      {/* Violet orbital ring */}
      <mesh
        ref={ringTwo}
        rotation={[Math.PI / 5, Math.PI / 3, 0]}
      >
        <torusGeometry args={[2.2, 0.014, 12, 120]} />

        <meshBasicMaterial
          color="#9b6dff"
          transparent
          opacity={0.65}
        />
      </mesh>

      {/* Outer orbital ring */}
      <mesh
        ref={ringThree}
        rotation={[Math.PI / 2, Math.PI / 5, 0]}
      >
        <torusGeometry args={[2.35, 0.009, 12, 120]} />

        <meshBasicMaterial
          color="#67e8f9"
          transparent
          opacity={0.35}
        />
      </mesh>

      {/* Holographic platform */}
      <group position={[0, -1.95, 0]}>

        <mesh rotation={[-Math.PI / 2, 0, 0]}>
          <circleGeometry args={[1.8, 64]} />

          <meshBasicMaterial
            color="#00e5c3"
            transparent
            opacity={0.045}
            depthWrite={false}
          />
        </mesh>

        {/* Outer platform ring */}
        <mesh rotation={[Math.PI / 2, 0, 0]}>
          <torusGeometry args={[1.8, 0.025, 12, 100]} />

          <meshBasicMaterial color="#00e5c3" />
        </mesh>

        {/* Middle platform ring */}
        <mesh rotation={[Math.PI / 2, 0, 0]}>
          <torusGeometry args={[1.45, 0.018, 12, 100]} />

          <meshBasicMaterial
            color="#9b6dff"
            transparent
            opacity={0.8}
          />
        </mesh>

        {/* Inner platform ring */}
        <mesh rotation={[Math.PI / 2, 0, 0]}>
          <torusGeometry args={[1.1, 0.012, 12, 100]} />

          <meshBasicMaterial
            color="#67e8f9"
            transparent
            opacity={0.5}
          />
        </mesh>

      </group>

    </group>
  );
}
