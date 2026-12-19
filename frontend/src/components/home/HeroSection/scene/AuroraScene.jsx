
import { useMemo, useRef } from 'react';
import { Canvas, useFrame } from '@react-three/fiber';

import FloatingPhone from './FloatingPhone';
import OrbitalRings from './OrbitalRings';

function AuroraParticles() {
  const particlesRef = useRef();

  const positions = useMemo(() => {
    const count = 180;
    const points = new Float32Array(count * 3);

    for (let i = 0; i < count; i++) {
      points[i * 3] = (Math.random() - 0.5) * 12;

      points[i * 3 + 1] = (Math.random() - 0.5) * 8;

      points[i * 3 + 2] = (Math.random() - 0.5) * 8;
    }

    return points;
  }, []);

  useFrame((state, delta) => {
    if (particlesRef.current) {
      particlesRef.current.rotation.y += delta * 0.025;
    }
  });

  return (
    <points ref={particlesRef}>

      <bufferGeometry>
        <bufferAttribute
          attach="attributes-position"
          args={[positions, 3]}
        />
      </bufferGeometry>

      <pointsMaterial
        color="#67e8f9"
        size={0.025}
        transparent
        opacity={0.65}
        sizeAttenuation
        depthWrite={false}
      />

    </points>
  );
}

export default function AuroraScene() {
  return (
    <div
      style={{
        width: '100%',
        height: '520px',
        background: '#080b14'
      }}
    >

      <Canvas
        camera={{
          position: [3, 2, 8],
          fov: 42
        }}
        dpr={[1, 1.5]}
        fallback={<p>3D preview is unavailable.</p>}
      >

        {/* Dark cinematic background */}
        <color
          attach="background"
          args={['#080b14']}
        />

        {/* Ambient lighting */}
        <ambientLight intensity={1.5} />

        {/* Main studio light */}
        <directionalLight
          position={[4, 5, 5]}
          intensity={3.5}
          color="#ffffff"
        />

        {/* Mint accent lighting */}
        <pointLight
          position={[3, 1, 2]}
          intensity={25}
          color="#00e5c3"
        />

        {/* Violet accent lighting */}
        <pointLight
          position={[-3, 2, -2]}
          intensity={30}
          color="#9b6dff"
        />

        {/* Rear studio light */}
        <directionalLight
          position={[0, 2, -5]}
          intensity={2.5}
          color="#c4b5fd"
        />

        {/* Bottom holographic lighting */}
        <pointLight
          position={[0, -1.8, 1]}
          intensity={8}
          color="#00e5c3"
        />

        {/* Background particles */}
        <AuroraParticles />

        {/* Animated orbital rings */}
        <OrbitalRings />

        {/* Custom smartphone */}
        <FloatingPhone />

      </Canvas>

    </div>
  );
}
