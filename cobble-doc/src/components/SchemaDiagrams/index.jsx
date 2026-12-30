import React from 'react';
import useDocusaurusContext from '@docusaurus/useDocusaurusContext';
import styles from './styles.module.css';

// Two circles of radius 35 intersect at (84, 20) and (84, 76).
const union = 'M84 20 a35 35 0 1 0 0 56 a35 35 0 1 0 0 -56 Z';
const intersection = 'M84 20 a35 35 0 0 0 0 56 a35 35 0 0 0 0 -56 Z';

export function TypeSets() {
    const en = useDocusaurusContext().i18n.currentLocale === 'en';
    return (
        <figure className={`${styles.figure} ${styles.composition}`}>
            <div className={styles.sets}>
                {[
                    ['anyOf', union],
                    ['oneOf', union + intersection],
                    ['allOf', intersection],
                ].map(([name, path]) => (
                    <div key={name}>
                        <svg viewBox="0 0 168 96" aria-hidden="true">
                            <path d={path} fill="currentColor" fillRule="evenodd" />
                            <g fill="none" stroke="currentColor" strokeWidth="1.8">
                                <circle cx="63" cy="48" r="35"/>
                                <circle cx="105" cy="48" r="35"/>
                            </g>
                            <g className={styles.numbers} textAnchor="middle">
                                <text x="49" y="54">4</text>{' '}
                                <text x="84" y="54">6</text>{' '}
                                <text x="119" y="54">9</text>{' '}
                                <text x="151" y="23">5</text>{' '}
                            </g>
                        </svg>{' '}
                        {name}
                    </div>
                ))}
            </div>
            <figcaption>{en ? 'The left circle contains multiples of 2 and the right circle contains multiples of 3. Shading marks accepted values.' : '左圈是 2 的倍数，右圈是 3 的倍数。落在着色区域内的数可以通过校验。'}</figcaption>
        </figure>
    );
}
