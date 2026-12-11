
import { useRef, useMemo } from 'react';
import { Canvas, useFrame } from '@react-three/fiber';
import { Float, Line, Sphere } from '@react-three/drei';
import * as THREE from 'three';

function Nodes() {
  const group = useRef<THREE.Group>(null!);
  const pts = useMemo(() => {
    const arr: [number,number,number][] = [];
    for (let i=0;i<18;i++) {
      const a = (i/18)*Math.PI*2;
      const r = 1.6 + (i%3)*0.35;
      arr.push([Math.cos(a)*r, (Math.sin(i*1.3))*0.8, Math.sin(a)*r]);
    }
    return arr;
  }, []);
  const links = useMemo(() => {
    const l: [[number,number,number],[number,number,number]][] = [];
    for (let i=0;i<pts.length;i++){
      l.push([pts[i], pts[(i+1)%pts.length]]);
      if (i%3===0) l.push([pts[i], pts[(i+5)%pts.length]]);
    }
    return l;
  }, [pts]);
  useFrame((_, d) => { if(group.current){ group.current.rotation.y += d*0.12; group.current.rotation.x = Math.sin(Date.now()*0.0002)*0.08; }});
  return (
    <group ref={group}>
      {links.map((l,idx)=>(
        <Line key={idx} points={l} color="#6fded0" lineWidth={1} transparent opacity={0.25} />
      ))}
      {pts.map((p,idx)=>(
        <Float key={idx} speed={1.2} floatIntensity={0.2} rotationIntensity={0.1}>
          <Sphere args={[idx%4===0?0.11:0.07, 16, 16]} position={p}>
            <meshStandardMaterial color={idx%4===0? '#8af2e6' : '#6aa9ff'} emissive={idx%4===0? '#3fd8c8':'#3a78d8'} emissiveIntensity={1.2} roughness={0.2} metalness={0.4} />
          </Sphere>
        </Float>
      ))}
      <Sphere args={[0.22, 24, 24]} position={[0,0,0]}>
        <meshStandardMaterial color="#d9fbff" emissive="#7ae7d9" emissiveIntensity={1.6} roughness={0.1} metalness={0.3} />
      </Sphere>
    </group>
  );
}

export default function NetworkScene(){
  const reduced = typeof window !== 'undefined' && window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;
  if (reduced) return <div style={{width:'100%',height:'100%',display:'flex',alignItems:'center',justifyContent:'center',color:'#7ae7d9',fontSize:13}}>Live trial network visualization</div>;
  return (
    <Canvas camera={{ position: [0, 0.8, 4.2], fov: 50 }} dpr={[1,1.8]} gl={{ antialias: true, alpha: true }}>
      <ambientLight intensity={0.6} />
      <pointLight position={[3,3,3]} intensity={18} color="#7ae7d9" />
      <pointLight position={[-3,-2,2]} intensity={10} color="#6aa9ff" />
      <fog attach="fog" args={['#0a1d28', 4, 8]} />
      <Nodes />
    </Canvas>
  );
}
