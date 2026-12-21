import type { Card, Comparison, Level } from '../../api/types'

export type Conformity = 'CONFORM' | 'MINOR_DEVIATION' | 'MAJOR_DEVIATION'

export interface Evaluation {
  measuredValue: number
  threshold: number
  comparison: Comparison
  deviationRate: number
  conformity: Conformity
}

export interface ReviewOutcome {
  card: Card
  evaluation: Evaluation
  previousLevel: Level
  waived: boolean
}
