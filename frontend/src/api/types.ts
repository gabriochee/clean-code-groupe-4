export type MetricCode =
  | 'TEST_COVERAGE'
  | 'CYCLOMATIC_COMPLEXITY'
  | 'FUNCTION_LENGTH'
  | 'PARAMETER_COUNT'
  | 'DUPLICATION_RATE'

export type Comparison = 'AT_LEAST' | 'AT_MOST'

export type Level =
  | 'LEVEL_1'
  | 'LEVEL_2'
  | 'LEVEL_3'
  | 'LEVEL_4'
  | 'LEVEL_5'
  | 'LEVEL_6'
  | 'STABILIZED'

export interface Metric {
  code: MetricCode
  label: string
  unit: string
  comparison: Comparison
}

export interface CardUserData {
  module: string
  metric: MetricCode
  threshold: number
  tags?: string[]
}

export interface Card extends CardUserData {
  id: string
  level: Level
  lastReviewDate?: string | null
}
